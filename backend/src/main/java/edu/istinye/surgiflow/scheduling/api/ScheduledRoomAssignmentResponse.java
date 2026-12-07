package edu.istinye.surgiflow.scheduling.api;

import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import java.time.Instant;
import java.util.UUID;
import java.util.List;
import edu.istinye.surgiflow.scheduling.domain.AssignmentStatus;

public record ScheduledRoomAssignmentResponse(UUID id, UUID caseId, String caseCode,
                                              UUID roomId, String roomCode,
                                              Instant startsAt, Instant endsAt, Instant turnoverEnd,
                                              List<UUID> staffIds, List<UUID> equipmentIds,
                                              AssignmentStatus status, Instant createdAt) {
    public static ScheduledRoomAssignmentResponse from(ScheduledRoomAssignment value) {
        return new ScheduledRoomAssignmentResponse(value.id(), value.caseId(), value.caseCode(), value.roomId(),
                value.roomCode(), value.startsAt(), value.endsAt(), value.turnoverEnd(),
                value.staffIds(), value.equipmentIds(), value.status(), value.createdAt());
    }
}
