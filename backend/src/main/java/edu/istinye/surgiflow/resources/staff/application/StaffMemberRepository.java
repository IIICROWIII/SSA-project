package edu.istinye.surgiflow.resources.staff.application;

import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import java.util.List;
import java.util.UUID;

public interface StaffMemberRepository {
    StaffMember save(StaffMember member);
    List<StaffMember> findAll();
    /** Locks the selected staff rows until the current scheduling transaction completes. */
    List<StaffMember> findByIdsForUpdate(List<UUID> ids);
    boolean existsByStaffCode(String staffCode);
}
