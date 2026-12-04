package edu.istinye.surgiflow.cases.api;

import edu.istinye.surgiflow.cases.domain.CasePriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import java.util.Set;

public record CreateSurgeryCaseRequest(
        @NotBlank String requesterReference,
        @NotNull CasePriority priority,
        @Positive int expectedDurationMinutes,
        @NotNull Instant requestedWindowStart,
        @NotNull Instant requestedWindowEnd,
        @NotEmpty Set<@NotBlank String> requiredCapabilities
) { }
