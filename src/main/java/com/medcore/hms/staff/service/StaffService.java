package com.medcore.hms.staff.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.staff.dto.StaffRequest;
import com.medcore.hms.staff.dto.StaffResponse;
import com.medcore.hms.staff.entity.Staff;
import com.medcore.hms.staff.repository.StaffRepository;
import com.medcore.hms.department.repository.DepartmentRepository;
import com.medcore.hms.hospital.repository.HospitalRepository;
import com.medcore.hms.user.entity.Role;
import com.medcore.hms.user.entity.User;
import com.medcore.hms.user.repository.UserRepository;

@Service
public class StaffService {

    private final StaffRepository staffRepository;
    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public StaffService(
            StaffRepository staffRepository,
            HospitalRepository hospitalRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository) {

        this.staffRepository = staffRepository;
        this.hospitalRepository = hospitalRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    public StaffResponse createStaff(StaffRequest request) {

        validateHospitalAccess(request.getHospitalId());
        validateUser(request.getUserId(), request.getHospitalId());

        validateDepartment(
                request.getDepartmentId(),
                request.getHospitalId());

        if (staffRepository.existsByUserId(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already registered as staff");
        }

        String employeeCode = request.getEmployeeCode().trim();

        if (staffRepository.existsByEmployeeCodeAndHospitalId(
                employeeCode, request.getHospitalId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Employee code already exists");
        }

        Staff staff = new Staff();
        staff.setHospitalId(request.getHospitalId());
        staff.setUserId(request.getUserId());
        staff.setDepartmentId(request.getDepartmentId());
        staff.setEmployeeCode(employeeCode);
        staff.setDesignation(request.getDesignation().trim());
        staff.setEmploymentType(request.getEmploymentType());
        staff.setJoiningDate(request.getJoiningDate());

        return new StaffResponse(
                staffRepository.save(staff));
    }

    public List<StaffResponse> getAllStaff(Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return staffRepository.findAllByHospitalId(hospitalId)
                .stream()
                .map(StaffResponse::new)
                .toList();
    }

    public StaffResponse getStaffById(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return new StaffResponse(findStaff(id, hospitalId));
    }

    public StaffResponse updateStaff(
            Long id, Long hospitalId, StaffRequest request) {

        validateHospitalAccess(hospitalId);

        if (!hospitalId.equals(request.getHospitalId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hospital ID mismatch");
        }

        Staff staff = findStaff(id, hospitalId);

        if (!staff.getEmployeeCode().equalsIgnoreCase(
                request.getEmployeeCode().trim())
                && staffRepository.existsByEmployeeCodeAndHospitalId(
                        request.getEmployeeCode().trim(), hospitalId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Employee code already exists");
        }

        if (!staff.getUserId().equals(request.getUserId())
                && staffRepository.existsByUserId(request.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already registered as staff");
        }

        validateUser(request.getUserId(), hospitalId);

        validateDepartment(
                request.getDepartmentId(),
                hospitalId);

        staff.setUserId(request.getUserId());
        staff.setDepartmentId(request.getDepartmentId());
        staff.setEmployeeCode(request.getEmployeeCode().trim());
        staff.setDesignation(request.getDesignation().trim());
        staff.setEmploymentType(request.getEmploymentType());
        staff.setJoiningDate(request.getJoiningDate());

        return new StaffResponse(
                staffRepository.save(staff));
    }

    public void deleteStaff(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        staffRepository.delete(findStaff(id, hospitalId));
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

        User currentUser = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));

        if (currentUser.getRole() != Role.SUPER_ADMIN) {

            if (currentUser.getHospitalId() == null
                    || !currentUser.getHospitalId().equals(hospitalId)) {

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

    private void validateUser(Long userId, Long hospitalId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if (user.getHospitalId() == null
                || !user.getHospitalId().equals(hospitalId)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User does not belong to this hospital");
        }

        Role role = user.getRole();

        if (role != Role.NURSE
                && role != Role.RECEPTIONIST
                && role != Role.LAB_TECHNICIAN
                && role != Role.PHARMACIST
                && role != Role.ACCOUNTANT) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Linked user must have a valid staff role");
        }
    }

    private void validateDepartment(
            Long departmentId, Long hospitalId) {

        if (departmentId != null
                && departmentRepository.findByIdAndHospitalId(
                        departmentId, hospitalId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Department not found in this hospital");
        }
    }

    private Staff findStaff(Long id, Long hospitalId) {

        return staffRepository.findByIdAndHospitalId(id, hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Staff member not found"));
    }
}