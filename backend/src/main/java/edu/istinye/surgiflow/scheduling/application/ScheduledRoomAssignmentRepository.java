package edu.istinye.surgiflow.scheduling.application;

import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduledRoomAssignmentRepository {
    ScheduledRoomAssignment save(ScheduledRoomAssignment assignment);
    Optional<ScheduledRoomAssignment> findByCaseId(UUID caseId);
    boolean existsRoomOverlap(UUID roomId, Instant startsAt, Instant endsAt);
    void cancelByCaseId(UUID caseId, String reason);
    List<ScheduledRoomAssignment> findOverlapping(Instant startsAt, Instant endsAt);
    List<ScheduledRoomAssignment> findAllOrderByStartsAt();
}
