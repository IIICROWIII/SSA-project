package edu.istinye.surgiflow.audit.infrastructure.persistence;

import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_events")
public class AuditEventEntity {
    @Id private UUID id;
    @Column(name = "occurred_at", nullable = false) private Instant occurredAt;
    @Column(name = "actor_id", nullable = false, length = 80) private String actorId;
    @Column(name = "actor_name", nullable = false, length = 120) private String actorName;
    @Column(name = "actor_role", nullable = false, length = 24) private String actorRole;
    @Column(nullable = false, length = 48) private String action;
    @Column(name = "entity_type", nullable = false, length = 24) private String entityType;
    @Column(name = "entity_id", nullable = false, length = 80) private String entityId;
    @Column(nullable = false, length = 1000) private String summary;
    protected AuditEventEntity() { }
    public AuditEventEntity(UUID id, Instant occurredAt, String actorId, String actorName, String actorRole,
                            String action, String entityType, String entityId, String summary) {
        this.id=id; this.occurredAt=occurredAt; this.actorId=actorId; this.actorName=actorName; this.actorRole=actorRole;
        this.action=action; this.entityType=entityType; this.entityId=entityId; this.summary=summary;
    }
    public UUID getId(){return id;} public Instant getOccurredAt(){return occurredAt;}
    public String getActorName(){return actorName;} public String getActorRole(){return actorRole;}
    public String getAction(){return action;} public String getEntityType(){return entityType;}
    public String getEntityId(){return entityId;} public String getSummary(){return summary;}
    public static AuditEventEntity of(ApplicationUser actor, String action, String entityType, String entityId,
                                     String summary, Instant at) {
        return new AuditEventEntity(UUID.randomUUID(), at, actor == null ? "anonymous" : actor.id().toString(),
                actor == null ? "Anonymous" : actor.displayName(), actor == null ? "ANONYMOUS" : actor.role().name(),
                action, entityType, entityId == null ? "unknown" : entityId, summary);
    }
}
