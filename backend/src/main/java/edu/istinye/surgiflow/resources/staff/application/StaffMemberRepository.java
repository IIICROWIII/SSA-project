package edu.istinye.surgiflow.resources.staff.application;

import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import java.util.List;

public interface StaffMemberRepository {
    StaffMember save(StaffMember member);
    List<StaffMember> findAll();
    boolean existsByStaffCode(String staffCode);
}
