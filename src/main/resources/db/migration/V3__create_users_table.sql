CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    user_role VARCHAR(30) NOT NULL,
    hospital_id BIGINT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_hospital
        FOREIGN KEY (hospital_id)
        REFERENCES hospitals(id),

    CONSTRAINT chk_user_role
        CHECK (user_role IN (
            'SUPER_ADMIN',
            'HOSPITAL_ADMIN',
            'DOCTOR',
            'NURSE',
            'RECEPTIONIST',
            'LAB_TECHNICIAN',
            'PHARMACIST',
            'ACCOUNTANT',
            'PATIENT'
        ))
);
