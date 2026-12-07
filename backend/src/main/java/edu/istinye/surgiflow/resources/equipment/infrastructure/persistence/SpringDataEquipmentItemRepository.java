package edu.istinye.surgiflow.resources.equipment.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface SpringDataEquipmentItemRepository extends JpaRepository<EquipmentItemEntity, UUID> {
    boolean existsByEquipmentCode(String equipmentCode);
    List<EquipmentItemEntity> findAllByOrderByEquipmentCodeAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EquipmentItemEntity e where e.id in :ids order by e.id")
    List<EquipmentItemEntity> findByIdsForUpdate(@Param("ids") List<UUID> ids);
}
