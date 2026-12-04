package edu.istinye.surgiflow.integration.frontend.cases;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.Set;

public record FrontendCreateCaseRequest(
        @NotBlank String procedure,
        @NotBlank String surgeonId,
        @NotNull FrontendPriority priority,
        @Positive int durationMin,
        @NotEmpty Set<@NotBlank String> requiredCapabilities,
        Set<@NotBlank String> requiredEquipmentTypes,
        @NotNull LocalDate preferredDate,
        @NotNull FrontendPreferredWindow preferredWindow,
        String notes
) {
    public FrontendCreateCaseRequest {
        requiredEquipmentTypes = requiredEquipmentTypes == null ? Set.of() : Set.copyOf(requiredEquipmentTypes);
    }
}
