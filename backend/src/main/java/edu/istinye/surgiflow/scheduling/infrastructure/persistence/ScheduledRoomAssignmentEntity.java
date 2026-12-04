package edu.istinye.surgiflow.scheduling.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected ScheduledRoomAssignmentEntity() { }
    public ScheduledRoomAssignmentEntity(UUID id, UUID caseId, String caseCode, UUID roomId, String roomCode,
                                         Instant startsAt, Instant endsAt, Instant createdAt) {
        this.id=id; this.caseId=caseId; this.caseCode=caseCode; this.roomId=roomId; this.roomCode=roomCode;
        this.startsAt=startsAt; this.endsAt=endsAt; this.createdAt=createdAt;
    }
    public UUID getId() { return id; }
    public UUID getCaseId() { return caseId; }
    public String getCaseCode() { return caseCode; }
    public UUID getRoomId() { return roomId; }
    public String getRoomCode() { return roomCode; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public Instant getCreatedAt() { return createdAt; }
}
