package com.medcore.hms.staff.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medcore.hms.staff.entity.Staff;

public interface StaffRepository extends JpaRepository<Staff, Long> {

    List<Staff> findAllByHospitalId(Long hospitalId);

    Optional<Staff> findByIdAndHospitalId(Long id, Long hospitalId);

    boolean existsByEmployeeCodeAndHospitalId(
            String employeeCode, Long hospitalId);

    boolean existsByUserId(Long userId);
}
