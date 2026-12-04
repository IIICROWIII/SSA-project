package edu.istinye.surgiflow.resources.equipment.application;

import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import java.util.List;

public interface EquipmentItemRepository {
    EquipmentItem save(EquipmentItem item);
    List<EquipmentItem> findAll();
    boolean existsByEquipmentCode(String equipmentCode);
}
