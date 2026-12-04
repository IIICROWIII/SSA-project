package edu.istinye.surgiflow.resources.api;

import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record OperatingRoomResponse(
        UUID id,
        String roomCode,
        String name,
        String location,
        Set<String> capabilities,
        boolean active,
        Instant createdAt
) {
    public static OperatingRoomResponse from(OperatingRoom room) {
        return new OperatingRoomResponse(room.id(), room.roomCode(), room.name(), room.location(),
                room.capabilities(), room.active(), room.createdAt());
    }
}
