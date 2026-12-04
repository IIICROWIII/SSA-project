package edu.istinye.surgiflow.resources.availability.domain;

import java.time.Instant;
import java.util.UUID;

public record RoomUnavailablePeriod(UUID id, UUID roomId, Instant startsAt, Instant endsAt,
                                    RoomBlockReason reason, Instant createdAt) {
    public RoomUnavailablePeriod {
        if (id == null || roomId == null || createdAt == null) throw new IllegalArgumentException("Block identifiers and creation time are required.");
        if (startsAt == null || endsAt == null || !endsAt.isAfter(startsAt)) throw new IllegalArgumentException("Block end must be later than its start.");
        if (reason == null) throw new IllegalArgumentException("A block reason is required.");
    }
}
