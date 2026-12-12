package com.medcore.hms.record.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medcore.hms.record.entity.MedicalRecord;

public interface MedicalRecordRepository
        extends JpaRepository<MedicalRecord, Long> {

    List<MedicalRecord> findAllByHospitalIdAndPatientId(
            Long hospitalId, Long patientId);

    Optional<MedicalRecord> findByIdAndHospitalId(
            Long id, Long hospitalId);
}
