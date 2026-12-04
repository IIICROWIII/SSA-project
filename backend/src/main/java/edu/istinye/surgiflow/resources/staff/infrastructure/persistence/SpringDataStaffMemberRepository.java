package edu.istinye.surgiflow.resources.staff.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataStaffMemberRepository extends JpaRepository<StaffMemberEntity, UUID> {
    boolean existsByStaffCode(String staffCode);
    List<StaffMemberEntity> findAllByOrderByStaffCodeAsc();
}
