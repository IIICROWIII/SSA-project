CREATE TABLE IF NOT EXISTS surgery_case_capabilities (
    case_id UUID NOT NULL REFERENCES surgery_cases(id) ON DELETE CASCADE,
    capability VARCHAR(80) NOT NULL,
    PRIMARY KEY (case_id, capability)
);
