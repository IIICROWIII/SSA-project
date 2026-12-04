package edu.istinye.surgiflow.scheduling.infrastructure.persistence;

import edu.istinye.surgiflow.scheduling.application.ScheduledRoomAssignmentRepository;
import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class ScheduledRoomAssignmentPersistenceAdapter implements ScheduledRoomAssignmentRepository {
    private final SpringDataScheduledRoomAssignmentRepository repository;
    public ScheduledRoomAssignmentPersistenceAdapter(SpringDataScheduledRoomAssignmentRepository repository) { this.repository = repository; }
    @Override public ScheduledRoomAssignment save(ScheduledRoomAssignment assignment) {
        ScheduledRoomAssignmentEntity entity = repository.save(new ScheduledRoomAssignmentEntity(assignment.id(),
                assignment.caseId(), assignment.caseCode(), assignment.roomId(), assignment.roomCode(),
                assignment.startsAt(), assignment.endsAt(), assignment.createdAt()));
        return toDomain(entity);
    }
    @Override public Optional<ScheduledRoomAssignment> findByCaseId(UUID caseId) {
        return repository.findByCaseId(caseId).map(this::toDomain);
    }
    @Override public boolean existsRoomOverlap(UUID roomId, Instant startsAt, Instant endsAt) {
        return repository.existsByRoomIdAndStartsAtLessThanAndEndsAtGreaterThan(roomId, endsAt, startsAt);
    }
    @Override public List<ScheduledRoomAssignment> findOverlapping(Instant startsAt, Instant endsAt) {
        return repository.findByStartsAtBeforeAndEndsAtAfterOrderByStartsAtAsc(endsAt, startsAt)
                .stream().map(this::toDomain).toList();
    }
    @Override public List<ScheduledRoomAssignment> findAllOrderByStartsAt() {
        return repository.findAllByOrderByStartsAtAsc().stream().map(this::toDomain).toList();
    }
    private ScheduledRoomAssignment toDomain(ScheduledRoomAssignmentEntity entity) {
        return new ScheduledRoomAssignment(entity.getId(), entity.getCaseId(), entity.getCaseCode(), entity.getRoomId(), entity.getRoomCode(),
                entity.getStartsAt(), entity.getEndsAt(), entity.getCreatedAt());
    }
}
