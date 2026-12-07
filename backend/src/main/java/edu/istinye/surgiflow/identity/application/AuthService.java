package edu.istinye.surgiflow.identity.application;

import edu.istinye.surgiflow.audit.application.AuditLogService;
import edu.istinye.surgiflow.identity.api.BootstrapAdminRequest;
import edu.istinye.surgiflow.identity.api.CreateUserRequest;
import edu.istinye.surgiflow.identity.api.LoginRequest;
import edu.istinye.surgiflow.identity.api.LoginResponse;
import edu.istinye.surgiflow.identity.api.UserSummaryResponse;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.identity.domain.UserRole;
import edu.istinye.surgiflow.identity.infrastructure.persistence.ApplicationUserEntity;
import edu.istinye.surgiflow.identity.infrastructure.persistence.ApplicationUserJpaRepository;
import edu.istinye.surgiflow.identity.infrastructure.persistence.AuthSessionEntity;
import edu.istinye.surgiflow.identity.infrastructure.persistence.AuthSessionJpaRepository;
import edu.istinye.surgiflow.identity.infrastructure.persistence.BootstrapLockJpaRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import edu.istinye.surgiflow.resources.staff.application.StaffMemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final Duration SESSION_TTL = Duration.ofHours(8);
    private final ApplicationUserJpaRepository users;
    private final AuthSessionJpaRepository sessions;
    private final BootstrapLockJpaRepository bootstrapLocks;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final AuditLogService audit;
    private final StaffMemberRepository staff;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String dummyPasswordHash;

    public AuthService(ApplicationUserJpaRepository users, AuthSessionJpaRepository sessions,
                       BootstrapLockJpaRepository bootstrapLocks, PasswordEncoder passwordEncoder, Clock clock,
                       AuditLogService audit, StaffMemberRepository staff) {
        this.users = users; this.sessions = sessions; this.bootstrapLocks = bootstrapLocks;
        this.passwordEncoder = passwordEncoder; this.clock = clock;
        this.audit = audit; this.staff = staff;
        this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString() + "!Aa9");
    }

    @Transactional(readOnly = true)
    public List<UserSummaryResponse> listActiveUsers() {
        return users.findAllByActiveTrueOrderByDisplayNameAsc().stream().map(entity -> UserSummaryResponse.from(entity.toDomain())).toList();
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Optional<ApplicationUserEntity> found = users.findByEmailIgnoreCase(request.email().trim());
        boolean withinPasswordByteLimit = request.password().getBytes(StandardCharsets.UTF_8).length <= 72;
        boolean passwordMatches = withinPasswordByteLimit && passwordEncoder.matches(request.password(),
                found.map(ApplicationUserEntity::getPasswordHash).orElse(dummyPasswordHash));
        if (found.isEmpty() || !found.get().isActive() || !passwordMatches) {
            audit.recordSecurityEvent(null, "LOGIN_FAILED", "none", "Failed sign-in attempt.");
            throw new InvalidCredentialsException();
        }
        ApplicationUser user = found.get().toDomain();
        byte[] random = new byte[32]; secureRandom.nextBytes(random);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        var now = clock.instant();
        var expiresAt = now.plus(SESSION_TTL);
        sessions.save(new AuthSessionEntity(hash(token), user.id(), now, expiresAt));
        audit.record(user, "LOGIN_SUCCEEDED", "AUTH", user.id().toString(), "User signed in.");
        return new LoginResponse(UserSummaryResponse.from(user), token, expiresAt);
    }

    @Transactional(readOnly = true)
    public Optional<ApplicationUser> resolve(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        return sessions.findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(hash(token), clock.instant())
                .flatMap(session -> users.findById(session.getUserId()))
                .filter(ApplicationUserEntity::isActive).map(ApplicationUserEntity::toDomain);
    }

    @Transactional
    public void logout(String token) {
        if (token == null || token.isBlank()) return;
        var session = sessions.findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(hash(token), clock.instant()).orElse(null);
        if (session != null) {
            var user = users.findById(session.getUserId()).map(ApplicationUserEntity::toDomain).orElse(null);
            session.revoke(clock.instant());
            audit.record(user, "LOGOUT", "AUTH", session.getUserId().toString(), "User signed out.");
        }
    }

    @Transactional(readOnly = true)
    public boolean bootstrapRequired() { return users.count() == 0; }

    @Transactional
    public UserSummaryResponse bootstrap(BootstrapAdminRequest request) {
        validatePasswordByteLength(request.password());
        bootstrapLocks.findByIdForUpdate((short) 1).orElseThrow();
        if (users.count() != 0) throw new BootstrapAlreadyCompletedException();
        var created = users.save(new ApplicationUserEntity(UUID.randomUUID(), request.name().trim(),
                normalizeEmail(request.email()), passwordEncoder.encode(request.password()), UserRole.ADMIN,
                null, true, clock.instant()));
        audit.record(created.toDomain(), "ADMIN_BOOTSTRAPPED", "USER", created.getId().toString(), "Initial administrator account created.");
        return UserSummaryResponse.from(created.toDomain());
    }

    @Transactional
    public UserSummaryResponse createUser(CreateUserRequest request, ApplicationUser actor) {
        validatePasswordByteLength(request.password());
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) throw new DuplicateAccountException();
        validateStaffLink(request.role(), request.staffId());
        var created = users.save(new ApplicationUserEntity(UUID.randomUUID(), request.name().trim(), email,
                passwordEncoder.encode(request.password()), request.role(), request.staffId(), true, clock.instant()));
        audit.record(actor, "USER_CREATED", "USER", created.getId().toString(), "Created account for " + email + " with role " + request.role() + ".");
        return UserSummaryResponse.from(created.toDomain());
    }

    private void validateStaffLink(UserRole role, UUID staffId) {
        if (role == UserRole.SURGEON && staffId == null) throw new IllegalArgumentException("A surgeon account must be linked to an active surgeon staff member.");
        if (staffId == null) return;
        var member = staff.findAll().stream().filter(value -> value.id().equals(staffId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("The selected staff member does not exist."));
        if (!member.active()) throw new IllegalArgumentException("The selected staff member is inactive.");
        String expected = switch (role) {
            case SURGEON -> "SURGEON";
            case ANESTHESIA -> "ANESTHESIOLOGIST";
            case NURSE -> "NURSE";
            default -> null;
        };
        if (expected != null && !member.role().equals(expected) && !(role == UserRole.NURSE && member.role().equals("SCRUB_NURSE"))) {
            throw new IllegalArgumentException("The linked staff member role does not match the account role.");
        }
    }

    private static String normalizeEmail(String email) { return email.trim().toLowerCase(java.util.Locale.ROOT); }
    private static void validatePasswordByteLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must not exceed 72 UTF-8 bytes.");
        }
    }
    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (java.security.NoSuchAlgorithmException exception) { throw new IllegalStateException(exception); }
    }
}
