package edu.istinye.surgiflow.resources.availability.api;

import edu.istinye.surgiflow.resources.availability.domain.RoomBlockReason;
import edu.istinye.surgiflow.resources.availability.domain.RoomUnavailablePeriod;
import java.time.Instant;
import java.util.UUID;

public record RoomUnavailablePeriodResponse(UUID id, UUID roomId, Instant startsAt, Instant endsAt,
                                            RoomBlockReason reason, Instant createdAt) {
    public static RoomUnavailablePeriodResponse from(RoomUnavailablePeriod value) {
        return new RoomUnavailablePeriodResponse(value.id(), value.roomId(), value.startsAt(), value.endsAt(), value.reason(), value.createdAt());
    }
}
