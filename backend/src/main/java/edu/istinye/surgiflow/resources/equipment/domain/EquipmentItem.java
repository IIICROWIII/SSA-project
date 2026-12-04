package edu.istinye.surgiflow.resources.equipment.domain;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record EquipmentItem(UUID id, String equipmentCode, String equipmentType, Set<String> capabilities,
                            boolean active, Instant createdAt) {
    public EquipmentItem {
        if (id == null || createdAt == null) throw new IllegalArgumentException("Equipment id and creation time are required.");
        if (equipmentCode == null || equipmentCode.isBlank()) throw new IllegalArgumentException("Equipment code is required.");
        if (equipmentType == null || equipmentType.isBlank()) throw new IllegalArgumentException("Equipment type is required.");
        if (capabilities == null || capabilities.isEmpty()) throw new IllegalArgumentException("At least one equipment capability is required.");
        if (capabilities.stream().anyMatch(value -> value == null || value.isBlank())) throw new IllegalArgumentException("Equipment capabilities cannot be blank.");
        equipmentCode = equipmentCode.trim().toUpperCase(java.util.Locale.ROOT);
        equipmentType = equipmentType.trim().toUpperCase(java.util.Locale.ROOT);
        capabilities = capabilities.stream().map(String::trim).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
