CREATE TABLE doctors (
    id BIGSERIAL PRIMARY KEY,
    hospital_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL UNIQUE,
    department_id BIGINT,
    license_number VARCHAR(100) NOT NULL UNIQUE,
    specialization VARCHAR(100) NOT NULL,
    qualification VARCHAR(150),
    experience_years INTEGER NOT NULL DEFAULT 0,
    consultation_fee NUMERIC(10, 2),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_doctors_hospital
        FOREIGN KEY (hospital_id) REFERENCES hospitals(id),

    CONSTRAINT fk_doctors_user
        FOREIGN KEY (user_id) REFERENCES users(id),

    CONSTRAINT fk_doctors_department
        FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE INDEX idx_doctors_hospital_id
ON doctors(hospital_id);

CREATE INDEX idx_doctors_department_id
ON doctors(department_id);


CREATE TABLE staff (
    id BIGSERIAL PRIMARY KEY,
    hospital_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL UNIQUE,
    department_id BIGINT,
    employee_code VARCHAR(30) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    employment_type VARCHAR(30),
    joining_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_staff_hospital
        FOREIGN KEY (hospital_id) REFERENCES hospitals(id),

    CONSTRAINT fk_staff_user
        FOREIGN KEY (user_id) REFERENCES users(id),

    CONSTRAINT fk_staff_department
        FOREIGN KEY (department_id) REFERENCES departments(id),

    CONSTRAINT uk_staff_employee_hospital
        UNIQUE (hospital_id, employee_code)
);

CREATE INDEX idx_staff_hospital_id
ON staff(hospital_id);

CREATE INDEX idx_staff_department_id
ON staff(department_id);
