package edu.istinye.surgiflow.resources.equipment.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataEquipmentItemRepository extends JpaRepository<EquipmentItemEntity, UUID> {
    boolean existsByEquipmentCode(String equipmentCode);
    List<EquipmentItemEntity> findAllByOrderByEquipmentCodeAsc();
}
