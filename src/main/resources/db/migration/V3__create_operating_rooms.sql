CREATE TABLE operating_rooms (
    id UUID PRIMARY KEY,
    room_code VARCHAR(24) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    location VARCHAR(160) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE operating_room_capabilities (
    room_id UUID NOT NULL REFERENCES operating_rooms(id) ON DELETE CASCADE,
    capability VARCHAR(80) NOT NULL,
    PRIMARY KEY (room_id, capability)
);

CREATE INDEX ix_operating_rooms_active_code ON operating_rooms (active, room_code);
