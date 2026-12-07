CREATE TABLE application_users (
    id UUID PRIMARY KEY,
    display_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(24) NOT NULL,
    staff_id UUID NULL REFERENCES staff_members(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_application_users_email UNIQUE (email),
    CONSTRAINT ck_application_users_role CHECK (role IN ('SCHEDULER', 'SURGEON', 'ANESTHESIA', 'NURSE', 'ADMIN'))
);

CREATE INDEX ix_application_users_active_role ON application_users (active, role);

CREATE TABLE application_user_bootstrap_lock (
    id SMALLINT PRIMARY KEY,
    CONSTRAINT ck_application_user_bootstrap_singleton CHECK (id = 1)
);
INSERT INTO application_user_bootstrap_lock (id) VALUES (1);
