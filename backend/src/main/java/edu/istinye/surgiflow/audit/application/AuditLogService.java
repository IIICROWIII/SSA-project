package edu.istinye.surgiflow.audit.application;

import edu.istinye.surgiflow.audit.api.AuditEventResponse;
import edu.istinye.surgiflow.audit.infrastructure.persistence.AuditEventEntity;
import edu.istinye.surgiflow.audit.infrastructure.persistence.AuditEventJpaRepository;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {
    private final AuditEventJpaRepository repository;
    private final Clock clock;
    public AuditLogService(AuditEventJpaRepository repository, Clock clock) { this.repository = repository; this.clock = clock; }

    @Transactional
    public void record(ApplicationUser actor, String action, String entityType, String entityId, String summary) {
        repository.save(AuditEventEntity.of(actor, action, entityType, entityId, safe(summary), clock.instant()));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordDenied(ApplicationUser actor, String path, String reason) {
        String sanitizedPath = path == null ? "unknown" : path.replaceAll("[^A-Za-z0-9_./{}-]", "");
        repository.save(AuditEventEntity.of(actor, "AUTHORIZATION_DENIED", "AUTH", "none",
                "Denied " + sanitizedPath + ": " + safe(reason), clock.instant()));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSecurityEvent(ApplicationUser actor, String action, String entityId, String summary) {
        repository.save(AuditEventEntity.of(actor, action, "AUTH", entityId, safe(summary), clock.instant()));
    }

    @Transactional(readOnly = true)
    public List<AuditEventResponse> list(String entityId) {
        var events = entityId == null || entityId.isBlank()
                ? repository.findAllByOrderByOccurredAtDesc()
                : repository.findByEntityIdOrderByOccurredAtDesc(entityId);
        return events.stream().limit(500).map(AuditEventResponse::from).toList();
    }

    private static String safe(String value) {
        if (value == null) return "";
        String normalized = value.replaceAll("[\\r\\n\\t]", " ").trim();
        return normalized.length() > 1000 ? normalized.substring(0, 1000) : normalized;
    }
}
