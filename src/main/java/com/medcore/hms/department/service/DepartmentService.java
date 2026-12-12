package com.medcore.hms.department.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.department.dto.DepartmentRequest;
import com.medcore.hms.department.dto.DepartmentResponse;
import com.medcore.hms.department.entity.Department;
import com.medcore.hms.department.repository.DepartmentRepository;
import com.medcore.hms.hospital.repository.HospitalRepository;
import com.medcore.hms.user.entity.Role;
import com.medcore.hms.user.entity.User;
import com.medcore.hms.user.repository.UserRepository;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            HospitalRepository hospitalRepository,
            UserRepository userRepository) {

        this.departmentRepository = departmentRepository;
        this.hospitalRepository = hospitalRepository;
        this.userRepository = userRepository;
    }

    public DepartmentResponse createDepartment(DepartmentRequest request) {

        validateHospitalAccess(request.getHospitalId());

        String name = request.getName().trim();

        if (departmentRepository.existsByHospitalIdAndNameIgnoreCase(
                request.getHospitalId(), name)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Department already exists in this hospital");
        }

        Department department = new Department();
        department.setHospitalId(request.getHospitalId());
        department.setName(name);
        department.setDescription(request.getDescription());

        return new DepartmentResponse(
                departmentRepository.save(department));
    }

    public List<DepartmentResponse> getAllDepartments(Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return departmentRepository.findAllByHospitalId(hospitalId)
                .stream()
                .map(DepartmentResponse::new)
                .toList();
    }

    public DepartmentResponse getDepartmentById(
            Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return new DepartmentResponse(
                findDepartment(id, hospitalId));
    }

    public DepartmentResponse updateDepartment(
            Long id, Long hospitalId, DepartmentRequest request) {

        validateHospitalAccess(hospitalId);

        if (!hospitalId.equals(request.getHospitalId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hospital ID mismatch");
        }

        Department department = findDepartment(id, hospitalId);
        String name = request.getName().trim();

        if (departmentRepository.existsByHospitalIdAndNameIgnoreCaseAndIdNot(
                hospitalId, name, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another department already uses this name");
        }

        department.setName(name);
        department.setDescription(request.getDescription());

        return new DepartmentResponse(
                departmentRepository.save(department));
    }

    public void deleteDepartment(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        Department department = findDepartment(id, hospitalId);

        departmentRepository.delete(department);
    }

    private void validateHospitalAccess(Long hospitalId) {

        if (hospitalId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hospital ID is required");
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));

        if (user.getRole() != Role.SUPER_ADMIN) {

            if (user.getHospitalId() == null
                    || !user.getHospitalId().equals(hospitalId)) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You cannot access this hospital");
            }
        }

        if (!hospitalRepository.existsById(hospitalId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Hospital not found");
        }
    }

    private Department findDepartment(Long id, Long hospitalId) {

        return departmentRepository.findByIdAndHospitalId(id, hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department not found"));
    }
}