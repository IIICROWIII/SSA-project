package edu.istinye.surgiflow.scheduling.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import edu.istinye.surgiflow.scheduling.domain.AssignmentStatus;

public interface SpringDataScheduledRoomAssignmentRepository extends JpaRepository<ScheduledRoomAssignmentEntity, UUID> {
    Optional<ScheduledRoomAssignmentEntity> findByCaseId(UUID caseId);
    @Query("select (count(a) > 0) from ScheduledRoomAssignmentEntity a where a.roomId = :roomId and a.status = :status and a.startsAt < :occupiedUntil and a.turnoverEnd > :startsAt")
    boolean existsRoomOverlap(@Param("roomId") UUID roomId, @Param("startsAt") Instant startsAt,
                              @Param("occupiedUntil") Instant occupiedUntil, @Param("status") AssignmentStatus status);
    @Query("select a from ScheduledRoomAssignmentEntity a where a.status = :status and a.startsAt < :dayEnd and a.turnoverEnd > :dayStart order by a.startsAt asc")
    List<ScheduledRoomAssignmentEntity> findOverlapping(@Param("dayStart") Instant dayStart,
                                                        @Param("dayEnd") Instant dayEnd,
                                                        @Param("status") AssignmentStatus status);
    List<ScheduledRoomAssignmentEntity> findAllByStatusOrderByStartsAtAsc(AssignmentStatus status);
}
