package edu.istinye.surgiflow.scheduling.domain;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

public record ScheduledRoomAssignment(UUID id, UUID caseId, String caseCode, UUID roomId, String roomCode,
                                      Instant startsAt, Instant endsAt, Instant turnoverEnd,
                                      List<UUID> staffIds, List<UUID> equipmentIds,
                                      AssignmentStatus status, String cancellationReason, Instant createdAt) {
    public ScheduledRoomAssignment {
        if (id == null || caseId == null || roomId == null || createdAt == null) {
            throw new IllegalArgumentException("Assignment identifiers and creation time are required.");
        }
        if (caseCode == null || caseCode.isBlank() || roomCode == null || roomCode.isBlank()) {
            throw new IllegalArgumentException("Case and room codes are required.");
        }
        if (startsAt == null || endsAt == null || !endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("Scheduled end must be later than its start.");
        }
        if (turnoverEnd == null || turnoverEnd.isBefore(endsAt)) throw new IllegalArgumentException("Turnover end cannot precede the procedure end.");
        staffIds = List.copyOf(staffIds == null ? List.of() : staffIds);
        equipmentIds = List.copyOf(equipmentIds == null ? List.of() : equipmentIds);
        if (status == null) throw new IllegalArgumentException("Assignment status is required.");
    }
}
