ALTER TABLE scheduled_room_assignments
    ADD COLUMN status VARCHAR(16) NOT NULL DEFAULT 'APPROVED',
    ADD COLUMN turnover_end TIMESTAMPTZ NOT NULL DEFAULT 'epoch',
    ADD COLUMN cancellation_reason VARCHAR(500) NULL;

UPDATE scheduled_room_assignments SET turnover_end = ends_at WHERE turnover_end = 'epoch';

ALTER TABLE scheduled_room_assignments
    ADD CONSTRAINT ck_scheduled_assignment_status CHECK (status IN ('APPROVED', 'CANCELLED')),
    ADD CONSTRAINT ck_scheduled_assignment_turnover CHECK (turnover_end >= ends_at);

CREATE TABLE scheduled_assignment_staff (
    assignment_id UUID NOT NULL REFERENCES scheduled_room_assignments(id) ON DELETE CASCADE,
    staff_id UUID NOT NULL REFERENCES staff_members(id),
    PRIMARY KEY (assignment_id, staff_id)
);

CREATE TABLE scheduled_assignment_equipment (
    assignment_id UUID NOT NULL REFERENCES scheduled_room_assignments(id) ON DELETE CASCADE,
    equipment_id UUID NOT NULL REFERENCES equipment_items(id),
    PRIMARY KEY (assignment_id, equipment_id)
);

CREATE INDEX ix_assignment_staff_member ON scheduled_assignment_staff (staff_id);
CREATE INDEX ix_assignment_equipment_item ON scheduled_assignment_equipment (equipment_id);
