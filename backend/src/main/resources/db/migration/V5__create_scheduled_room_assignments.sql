CREATE TABLE scheduled_room_assignments (
    id UUID PRIMARY KEY,
    case_id UUID NOT NULL UNIQUE REFERENCES surgery_cases(id),
    case_code VARCHAR(20) NOT NULL,
    room_id UUID NOT NULL REFERENCES operating_rooms(id),
    room_code VARCHAR(24) NOT NULL,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_scheduled_room_assignment_positive CHECK (ends_at > starts_at)
);

CREATE INDEX ix_scheduled_room_assignments_room_window
    ON scheduled_room_assignments (room_id, starts_at, ends_at);
