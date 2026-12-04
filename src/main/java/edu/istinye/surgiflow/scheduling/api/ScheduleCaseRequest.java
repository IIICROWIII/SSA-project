package edu.istinye.surgiflow.scheduling.api;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record ScheduleCaseRequest(@NotNull UUID caseId, @NotNull UUID roomId, @NotNull Instant startsAt) { }
