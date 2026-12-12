CREATE TABLE departments (
    id BIGSERIAL PRIMARY KEY,
    hospital_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_departments_hospital
        FOREIGN KEY (hospital_id)
        REFERENCES hospitals(id),

    CONSTRAINT uk_department_hospital_name
        UNIQUE (hospital_id, name)
);

CREATE INDEX idx_departments_hospital_id
ON departments(hospital_id);
