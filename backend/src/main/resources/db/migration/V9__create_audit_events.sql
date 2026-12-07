CREATE TABLE audit_events (
    id UUID PRIMARY KEY,
    occurred_at TIMESTAMPTZ NOT NULL,
    actor_id VARCHAR(80) NOT NULL,
    actor_name VARCHAR(120) NOT NULL,
    actor_role VARCHAR(24) NOT NULL,
    action VARCHAR(48) NOT NULL,
    entity_type VARCHAR(24) NOT NULL,
    entity_id VARCHAR(80) NOT NULL,
    summary VARCHAR(1000) NOT NULL
);

CREATE INDEX ix_audit_events_entity_time ON audit_events (entity_id, occurred_at DESC);
CREATE INDEX ix_audit_events_time ON audit_events (occurred_at DESC);
