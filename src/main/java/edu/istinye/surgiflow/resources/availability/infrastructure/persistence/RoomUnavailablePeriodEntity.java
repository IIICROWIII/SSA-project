package edu.istinye.surgiflow.resources.availability.infrastructure.persistence;

import edu.istinye.surgiflow.resources.availability.domain.RoomBlockReason;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "room_unavailable_periods")
public class RoomUnavailablePeriodEntity {
    @Id private UUID id;
    @Column(name = "room_id", nullable = false) private UUID roomId;
    @Column(name = "starts_at", nullable = false) private Instant startsAt;
    @Column(name = "ends_at", nullable = false) private Instant endsAt;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private RoomBlockReason reason;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected RoomUnavailablePeriodEntity() { }
    public RoomUnavailablePeriodEntity(UUID id, UUID roomId, Instant startsAt, Instant endsAt, RoomBlockReason reason, Instant createdAt) {
        this.id=id; this.roomId=roomId; this.startsAt=startsAt; this.endsAt=endsAt; this.reason=reason; this.createdAt=createdAt;
    }
    public UUID getId() { return id; }
    public UUID getRoomId() { return roomId; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public RoomBlockReason getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
