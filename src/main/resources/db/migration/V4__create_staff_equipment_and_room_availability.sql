CREATE TABLE staff_members (
    id UUID PRIMARY KEY,
    staff_code VARCHAR(24) NOT NULL UNIQUE,
    role VARCHAR(32) NOT NULL CHECK (role IN ('SURGEON', 'ANESTHESIOLOGIST', 'NURSE', 'TECHNICIAN', 'OTHER')),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE staff_capabilities (
    staff_id UUID NOT NULL REFERENCES staff_members(id) ON DELETE CASCADE,
    capability VARCHAR(80) NOT NULL,
    PRIMARY KEY (staff_id, capability)
);

CREATE TABLE equipment_items (
    id UUID PRIMARY KEY,
    equipment_code VARCHAR(24) NOT NULL UNIQUE,
    equipment_type VARCHAR(64) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE equipment_capabilities (
    equipment_id UUID NOT NULL REFERENCES equipment_items(id) ON DELETE CASCADE,
    capability VARCHAR(80) NOT NULL,
    PRIMARY KEY (equipment_id, capability)
);

CREATE TABLE room_unavailable_periods (
    id UUID PRIMARY KEY,
    room_id UUID NOT NULL REFERENCES operating_rooms(id) ON DELETE CASCADE,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    reason VARCHAR(20) NOT NULL CHECK (reason IN ('MAINTENANCE', 'CLEANING', 'STAFFING', 'OTHER')),
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ck_room_unavailability_positive CHECK (ends_at > starts_at)
);

CREATE INDEX ix_room_unavailability_room_window
    ON room_unavailable_periods (room_id, starts_at, ends_at);
CREATE INDEX ix_staff_members_active_code ON staff_members (active, staff_code);
CREATE INDEX ix_equipment_items_active_code ON equipment_items (active, equipment_code);
