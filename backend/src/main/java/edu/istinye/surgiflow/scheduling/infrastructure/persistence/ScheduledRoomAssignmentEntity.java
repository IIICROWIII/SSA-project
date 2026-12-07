package edu.istinye.surgiflow.scheduling.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.util.HashSet;
import java.util.Set;
import edu.istinye.surgiflow.scheduling.domain.AssignmentStatus;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "scheduled_room_assignments")
public class ScheduledRoomAssignmentEntity {
    @Id private UUID id;
    @Column(name = "case_id", nullable = false, unique = true) private UUID caseId;
    @Column(name = "case_code", nullable = false, length = 20) private String caseCode;
    @Column(name = "room_id", nullable = false) private UUID roomId;
    @Column(name = "room_code", nullable = false, length = 24) private String roomCode;
    @Column(name = "starts_at", nullable = false) private Instant startsAt;
    @Column(name = "ends_at", nullable = false) private Instant endsAt;
    @Column(name = "turnover_end", nullable = false) private Instant turnoverEnd;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "scheduled_assignment_staff", joinColumns = @JoinColumn(name = "assignment_id"))
    @Column(name = "staff_id", nullable = false) private Set<UUID> staffIds = new HashSet<>();
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "scheduled_assignment_equipment", joinColumns = @JoinColumn(name = "assignment_id"))
    @Column(name = "equipment_id", nullable = false) private Set<UUID> equipmentIds = new HashSet<>();
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private AssignmentStatus status;
    @Column(name = "cancellation_reason", length = 500) private String cancellationReason;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected ScheduledRoomAssignmentEntity() { }
    public ScheduledRoomAssignmentEntity(UUID id, UUID caseId, String caseCode, UUID roomId, String roomCode,
                                         Instant startsAt, Instant endsAt, Instant turnoverEnd,
                                         Set<UUID> staffIds, Set<UUID> equipmentIds, AssignmentStatus status,
                                         String cancellationReason, Instant createdAt) {
        this.id=id; this.caseId=caseId; this.caseCode=caseCode; this.roomId=roomId; this.roomCode=roomCode;
        this.startsAt=startsAt; this.endsAt=endsAt; this.turnoverEnd=turnoverEnd;
        this.staffIds=new HashSet<>(staffIds); this.equipmentIds=new HashSet<>(equipmentIds);
        this.status=status; this.cancellationReason=cancellationReason; this.createdAt=createdAt;
    }
    public UUID getId() { return id; }
    public UUID getCaseId() { return caseId; }
    public String getCaseCode() { return caseCode; }
    public UUID getRoomId() { return roomId; }
    public String getRoomCode() { return roomCode; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public Instant getTurnoverEnd() { return turnoverEnd; }
    public Set<UUID> getStaffIds() { return Set.copyOf(staffIds); }
    public Set<UUID> getEquipmentIds() { return Set.copyOf(equipmentIds); }
    public AssignmentStatus getStatus() { return status; }
    public String getCancellationReason() { return cancellationReason; }
    public Instant getCreatedAt() { return createdAt; }
    public void cancel(String reason) { status=AssignmentStatus.CANCELLED; cancellationReason=reason; }
}
