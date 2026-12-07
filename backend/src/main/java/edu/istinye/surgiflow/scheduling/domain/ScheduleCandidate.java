package edu.istinye.surgiflow.scheduling.domain;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.List;

public record ScheduleCandidate(UUID id, UUID roomId, String roomCode, Instant startsAt, Instant endsAt,
                                Set<String> matchedCapabilities, List<UUID> staffIds, List<UUID> equipmentIds,
                                int score, List<String> reasons, String explanation) {
    public ScheduleCandidate {
        staffIds = List.copyOf(staffIds);
        equipmentIds = List.copyOf(equipmentIds);
        reasons = List.copyOf(reasons);
    }
}
