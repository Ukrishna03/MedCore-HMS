package com.medcore.hms.prescription;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findAllByHospitalIdAndPatientId(
            Long hospitalId, Long patientId);

    Optional<Prescription> findByIdAndHospitalId(
            Long id, Long hospitalId);
}
