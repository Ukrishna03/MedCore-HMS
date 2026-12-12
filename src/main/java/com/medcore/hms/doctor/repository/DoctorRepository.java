package com.medcore.hms.doctor.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medcore.hms.doctor.entity.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findAllByHospitalId(Long hospitalId);

    Optional<Doctor> findByIdAndHospitalId(Long id, Long hospitalId);

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByUserId(Long userId);
}
