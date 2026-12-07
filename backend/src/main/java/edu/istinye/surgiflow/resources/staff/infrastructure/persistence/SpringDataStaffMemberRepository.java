package edu.istinye.surgiflow.resources.staff.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface SpringDataStaffMemberRepository extends JpaRepository<StaffMemberEntity, UUID> {
    boolean existsByStaffCode(String staffCode);
    List<StaffMemberEntity> findAllByOrderByStaffCodeAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StaffMemberEntity s where s.id in :ids order by s.id")
    List<StaffMemberEntity> findByIdsForUpdate(@Param("ids") List<UUID> ids);
}
