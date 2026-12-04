package edu.istinye.surgiflow.resources.staff.application;

import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterStaffMemberUseCase {
    private final StaffMemberRepository repository;
    private final Clock clock;

    public RegisterStaffMemberUseCase(StaffMemberRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public StaffMember register(String staffCode, String role, java.util.Set<String> capabilities) {
        String normalizedCode = staffCode.trim().toUpperCase(java.util.Locale.ROOT);
        if (repository.existsByStaffCode(normalizedCode)) throw new DuplicateStaffCodeException(normalizedCode);
        return repository.save(new StaffMember(UUID.randomUUID(), normalizedCode, role, capabilities, true, clock.instant()));
    }
}
