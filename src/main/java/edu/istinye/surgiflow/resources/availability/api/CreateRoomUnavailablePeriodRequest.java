package edu.istinye.surgiflow.resources.availability.api;

import edu.istinye.surgiflow.resources.availability.domain.RoomBlockReason;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record CreateRoomUnavailablePeriodRequest(
        @NotNull Instant startsAt,
        @NotNull Instant endsAt,
        @NotNull RoomBlockReason reason
) { }
