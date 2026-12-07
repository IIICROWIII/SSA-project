package edu.istinye.surgiflow.scheduling.api;

import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** UI adapter for approved or cancelled scheduled assignments. */
public record FrontendAssignmentResponse(
        UUID id,
        UUID caseId,
        UUID roomId,
        Instant start,
        Instant end,
        Instant turnoverEnd,
        List<String> staffIds,
        List<String> equipmentIds,
        String status,
        int version
) {
    public static FrontendAssignmentResponse from(ScheduledRoomAssignment value) {
        return new FrontendAssignmentResponse(value.id(), value.caseId(), value.roomId(),
                value.startsAt(), value.endsAt(), value.turnoverEnd(),
                value.staffIds().stream().map(UUID::toString).toList(),
                value.equipmentIds().stream().map(UUID::toString).toList(), value.status().name(), 0);
    }
}
