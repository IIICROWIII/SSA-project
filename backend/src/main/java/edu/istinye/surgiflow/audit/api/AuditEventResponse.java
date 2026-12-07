package edu.istinye.surgiflow.audit.api;

import edu.istinye.surgiflow.audit.infrastructure.persistence.AuditEventEntity;
import java.time.Instant;
import java.util.UUID;

public record AuditEventResponse(UUID id, Instant at, String actorName, String actorRole,
                                 String action, String entity, String entityId, String summary) {
    public static AuditEventResponse from(AuditEventEntity event) {
        return new AuditEventResponse(event.getId(), event.getOccurredAt(), event.getActorName(),
                event.getActorRole(), event.getAction(), event.getEntityType(), event.getEntityId(), event.getSummary());
    }
}
