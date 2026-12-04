CREATE TABLE frontend_case_details (
    case_id UUID PRIMARY KEY REFERENCES surgery_cases(id) ON DELETE CASCADE,
    procedure_name VARCHAR(180) NOT NULL,
    surgeon_id VARCHAR(80) NOT NULL,
    requested_by_id VARCHAR(80) NOT NULL,
    frontend_priority VARCHAR(16) NOT NULL,
    preferred_date DATE NOT NULL,
    preferred_window VARCHAR(16) NOT NULL,
    notes TEXT,
    CONSTRAINT ck_frontend_case_priority CHECK (frontend_priority IN ('ELECTIVE', 'URGENT', 'EMERGENCY')),
    CONSTRAINT ck_frontend_case_window CHECK (preferred_window IN ('MORNING', 'AFTERNOON', 'ANY'))
);

CREATE TABLE frontend_case_equipment_types (
    case_id UUID NOT NULL REFERENCES frontend_case_details(case_id) ON DELETE CASCADE,
    equipment_type VARCHAR(80) NOT NULL,
    PRIMARY KEY (case_id, equipment_type)
);

CREATE INDEX ix_frontend_case_details_preferred_date
    ON frontend_case_details (preferred_date, frontend_priority);
