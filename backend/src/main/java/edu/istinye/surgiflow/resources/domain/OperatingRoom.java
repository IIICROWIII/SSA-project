package edu.istinye.surgiflow.resources.domain;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record OperatingRoom(
        UUID id,
        String roomCode,
        String name,
        String location,
        Set<String> capabilities,
        boolean active,
        Instant createdAt
) {
    public OperatingRoom {
        if (id == null) throw new IllegalArgumentException("Room id is required.");
        if (roomCode == null || roomCode.isBlank()) throw new IllegalArgumentException("Room code is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Room name is required.");
        if (location == null || location.isBlank()) throw new IllegalArgumentException("Room location is required.");
        if (capabilities == null || capabilities.isEmpty()) throw new IllegalArgumentException("At least one room capability is required.");
        if (capabilities.stream().anyMatch(capability -> capability == null || capability.isBlank())) {
            throw new IllegalArgumentException("Room capabilities cannot be blank.");
        }
        if (createdAt == null) throw new IllegalArgumentException("Room creation time is required.");
        roomCode = roomCode.trim().toUpperCase(java.util.Locale.ROOT);
        name = name.trim();
        location = location.trim();
        capabilities = capabilities.stream().map(String::trim)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
