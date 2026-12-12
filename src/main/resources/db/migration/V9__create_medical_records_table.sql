CREATE TABLE medical_records (
    id BIGSERIAL PRIMARY KEY,
    hospital_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT,
    record_type VARCHAR(30) NOT NULL,
    title VARCHAR(150) NOT NULL,
    notes TEXT,
    record_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_records_hospital
        FOREIGN KEY (hospital_id) REFERENCES hospitals(id),

    CONSTRAINT fk_records_patient
        FOREIGN KEY (patient_id) REFERENCES patients(id),

    CONSTRAINT fk_records_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors(id)
);

CREATE INDEX idx_records_hospital_id
    ON medical_records(hospital_id);

CREATE INDEX idx_records_patient_id
    ON medical_records(patient_id);
