package edu.istinye.surgiflow.identity.infrastructure.persistence;

import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.identity.domain.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "application_users")
public class ApplicationUserEntity {
    @Id private UUID id;
    @Column(name = "display_name", nullable = false, length = 120) private String displayName;
    @Column(nullable = false, unique = true, length = 254) private String email;
    @Column(name = "password_hash", nullable = false, length = 100) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24) private UserRole role;
    @Column(name = "staff_id") private UUID staffId;
    @Column(nullable = false) private boolean active;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected ApplicationUserEntity() { }
    public ApplicationUserEntity(UUID id, String displayName, String email, String passwordHash,
                                 UserRole role, UUID staffId, boolean active, Instant createdAt) {
        this.id = id; this.displayName = displayName; this.email = email; this.passwordHash = passwordHash;
        this.role = role; this.staffId = staffId; this.active = active; this.createdAt = createdAt;
    }
    public UUID getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public UserRole getRole() { return role; }
    public UUID getStaffId() { return staffId; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setPasswordHash(String hash) { passwordHash = hash; }
    public void setActive(boolean value) { active = value; }
    public ApplicationUser toDomain() { return new ApplicationUser(id, displayName, email, passwordHash, role, staffId, active, createdAt); }
}
