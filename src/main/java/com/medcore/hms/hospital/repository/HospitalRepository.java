package com.medcore.hms.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.medcore.hms.hospital.entity.Hospital;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumberAndIdNot(String registrationNumber, Long id);
}
