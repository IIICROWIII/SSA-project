package edu.istinye.surgiflow.scheduling.infrastructure.persistence;

import edu.istinye.surgiflow.scheduling.application.ScheduledRoomAssignmentRepository;
import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import edu.istinye.surgiflow.scheduling.domain.AssignmentStatus;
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
                assignment.startsAt(), assignment.endsAt(), assignment.turnoverEnd(),
                java.util.Set.copyOf(assignment.staffIds()), java.util.Set.copyOf(assignment.equipmentIds()),
                assignment.status(), assignment.cancellationReason(), assignment.createdAt()));
        return toDomain(entity);
    }
    @Override public Optional<ScheduledRoomAssignment> findByCaseId(UUID caseId) {
        return repository.findByCaseId(caseId).map(this::toDomain);
    }
    @Override public boolean existsRoomOverlap(UUID roomId, Instant startsAt, Instant endsAt) {
        return repository.existsRoomOverlap(roomId, startsAt, endsAt, AssignmentStatus.APPROVED);
    }
    @Override public void cancelByCaseId(UUID caseId, String reason) {
        repository.findByCaseId(caseId).filter(entity -> entity.getStatus() == AssignmentStatus.APPROVED)
                .ifPresent(entity -> entity.cancel(reason));
    }
    @Override public List<ScheduledRoomAssignment> findOverlapping(Instant startsAt, Instant endsAt) {
        return repository.findOverlapping(startsAt, endsAt, AssignmentStatus.APPROVED)
                .stream().map(this::toDomain).toList();
    }
    @Override public List<ScheduledRoomAssignment> findAllOrderByStartsAt() {
        return repository.findAllByStatusOrderByStartsAtAsc(AssignmentStatus.APPROVED).stream().map(this::toDomain).toList();
    }
    private ScheduledRoomAssignment toDomain(ScheduledRoomAssignmentEntity entity) {
        return new ScheduledRoomAssignment(entity.getId(), entity.getCaseId(), entity.getCaseCode(), entity.getRoomId(), entity.getRoomCode(),
                entity.getStartsAt(), entity.getEndsAt(), entity.getTurnoverEnd(),
                entity.getStaffIds().stream().toList(), entity.getEquipmentIds().stream().toList(),
                entity.getStatus(), entity.getCancellationReason(), entity.getCreatedAt());
    }
}
