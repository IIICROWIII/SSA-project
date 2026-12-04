package edu.istinye.surgiflow.scheduling.api;

import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import java.time.Instant;
import java.util.UUID;

public record ScheduledRoomAssignmentResponse(UUID id, UUID caseId, String caseCode,
                                              UUID roomId, String roomCode,
                                              Instant startsAt, Instant endsAt, Instant createdAt) {
    public static ScheduledRoomAssignmentResponse from(ScheduledRoomAssignment value) {
        return new ScheduledRoomAssignmentResponse(value.id(), value.caseId(), value.caseCode(), value.roomId(),
                value.roomCode(), value.startsAt(), value.endsAt(), value.createdAt());
    }
}
