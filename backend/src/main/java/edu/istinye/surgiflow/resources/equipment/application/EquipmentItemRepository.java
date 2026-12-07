package edu.istinye.surgiflow.resources.equipment.application;

import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import java.util.List;
import java.util.UUID;

public interface EquipmentItemRepository {
    EquipmentItem save(EquipmentItem item);
    List<EquipmentItem> findAll();
    List<EquipmentItem> findByIdsForUpdate(List<UUID> ids);
    boolean existsByEquipmentCode(String equipmentCode);
}
