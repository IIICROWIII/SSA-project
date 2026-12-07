package edu.istinye.surgiflow.audit.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AuditEventJpaRepository extends JpaRepository<AuditEventEntity, UUID> {
    List<AuditEventEntity> findAllByOrderByOccurredAtDesc();
    List<AuditEventEntity> findByEntityIdOrderByOccurredAtDesc(String entityId);
}
