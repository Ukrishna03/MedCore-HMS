package com.medcore.hms.department.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medcore.hms.department.entity.Department;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {

    List<Department> findAllByHospitalId(Long hospitalId);

    Optional<Department> findByIdAndHospitalId(
            Long id, Long hospitalId);

    boolean existsByHospitalIdAndNameIgnoreCase(
            Long hospitalId, String name);

    boolean existsByHospitalIdAndNameIgnoreCaseAndIdNot(
            Long hospitalId, String name, Long id);
}
