CREATE TABLE surgery_cases (
    id UUID PRIMARY KEY,
    case_code VARCHAR(20) NOT NULL UNIQUE,
    requester_reference VARCHAR(80) NOT NULL,
    priority VARCHAR(16) NOT NULL,
    expected_duration_minutes INTEGER NOT NULL,
    requested_window_start TIMESTAMPTZ NOT NULL,
    requested_window_end TIMESTAMPTZ NOT NULL,
    status VARCHAR(32) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_surgery_case_duration_positive CHECK (expected_duration_minutes > 0),
    CONSTRAINT ck_surgery_case_window_valid CHECK (requested_window_end > requested_window_start),
    CONSTRAINT ck_surgery_case_priority CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT')),
    CONSTRAINT ck_surgery_case_status CHECK (status IN ('REQUESTED', 'READY_FOR_SCHEDULING', 'SCHEDULED', 'CANCELLED'))
);

CREATE TABLE surgery_case_capabilities (
    case_id UUID NOT NULL REFERENCES surgery_cases(id) ON DELETE CASCADE,
    capability VARCHAR(80) NOT NULL,
    PRIMARY KEY (case_id, capability)
);

CREATE INDEX ix_surgery_cases_status_window
    ON surgery_cases (status, requested_window_start, requested_window_end);
