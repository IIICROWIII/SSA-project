package edu.istinye.surgiflow.resources.equipment.api;

import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record EquipmentItemResponse(UUID id, String equipmentCode, String equipmentType, Set<String> capabilities, boolean active, Instant createdAt) {
    public static EquipmentItemResponse from(EquipmentItem value) {
        return new EquipmentItemResponse(value.id(), value.equipmentCode(), value.equipmentType(), value.capabilities(), value.active(), value.createdAt());
    }
}
