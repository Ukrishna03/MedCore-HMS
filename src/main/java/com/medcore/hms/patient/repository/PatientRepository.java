package com.medcore.hms.patient.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medcore.hms.patient.entity.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findAllByHospitalId(Long hospitalId);

    Optional<Patient> findByIdAndHospitalId(
            Long id, Long hospitalId);
}
