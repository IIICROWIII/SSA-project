package edu.istinye.surgiflow.resources.equipment.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record RegisterEquipmentItemRequest(
        @NotBlank @Size(max = 24) String equipmentCode,
        @NotBlank @Size(max = 64) String equipmentType,
        @NotEmpty Set<@NotBlank @Size(max = 80) String> capabilities
) { }
