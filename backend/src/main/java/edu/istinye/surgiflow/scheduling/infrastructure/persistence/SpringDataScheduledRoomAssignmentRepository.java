package edu.istinye.surgiflow.scheduling.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataScheduledRoomAssignmentRepository extends JpaRepository<ScheduledRoomAssignmentEntity, UUID> {
    Optional<ScheduledRoomAssignmentEntity> findByCaseId(UUID caseId);
    boolean existsByRoomIdAndStartsAtLessThanAndEndsAtGreaterThan(UUID roomId, Instant endsAt, Instant startsAt);
    List<ScheduledRoomAssignmentEntity> findByStartsAtBeforeAndEndsAtAfterOrderByStartsAtAsc(Instant dayEnd, Instant dayStart);
    List<ScheduledRoomAssignmentEntity> findAllByOrderByStartsAtAsc();
}
