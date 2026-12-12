package com.medcore.hms.doctor.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.doctor.dto.DoctorRequest;
import com.medcore.hms.doctor.dto.DoctorResponse;
import com.medcore.hms.doctor.entity.Doctor;
import com.medcore.hms.doctor.repository.DoctorRepository;
import com.medcore.hms.department.repository.DepartmentRepository;
import com.medcore.hms.hospital.repository.HospitalRepository;
import com.medcore.hms.user.entity.Role;
import com.medcore.hms.user.entity.User;
import com.medcore.hms.user.repository.UserRepository;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public DoctorService(
            DoctorRepository doctorRepository,
            HospitalRepository hospitalRepository,
            UserRepository userRepository,
            DepartmentRepository departmentRepository) {

        this.doctorRepository = doctorRepository;
        this.hospitalRepository = hospitalRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    public DoctorResponse createDoctor(DoctorRequest request) {

        validateHospitalAccess(request.getHospitalId());
        validateUser(request.getUserId(), request.getHospitalId());

        if (doctorRepository.existsByUserId(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already registered as a doctor");
        }

        if (doctorRepository.existsByLicenseNumber(
                request.getLicenseNumber().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "License number already exists");
        }

        validateDepartment(
                request.getDepartmentId(),
                request.getHospitalId());

        Doctor doctor = new Doctor();
        doctor.setHospitalId(request.getHospitalId());
        doctor.setUserId(request.getUserId());
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setLicenseNumber(request.getLicenseNumber().trim());
        doctor.setSpecialization(request.getSpecialization().trim());
        doctor.setQualification(request.getQualification());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setConsultationFee(request.getConsultationFee());

        return new DoctorResponse(
                doctorRepository.save(doctor));
    }

    public List<DoctorResponse> getAllDoctors(Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return doctorRepository.findAllByHospitalId(hospitalId)
                .stream()
                .map(DoctorResponse::new)
                .toList();
    }

    public DoctorResponse getDoctorById(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return new DoctorResponse(findDoctor(id, hospitalId));
    }

    public DoctorResponse updateDoctor(
            Long id, Long hospitalId, DoctorRequest request) {

        validateHospitalAccess(hospitalId);

        if (!hospitalId.equals(request.getHospitalId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hospital ID mismatch");
        }

        Doctor doctor = findDoctor(id, hospitalId);

        if (!doctor.getLicenseNumber().equalsIgnoreCase(
                request.getLicenseNumber().trim())
                && doctorRepository.existsByLicenseNumber(
                        request.getLicenseNumber().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "License number already exists");
        }

        if (!doctor.getUserId().equals(request.getUserId())
                && doctorRepository.existsByUserId(request.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already registered as a doctor");
        }

        validateUser(request.getUserId(), hospitalId);

        validateDepartment(
                request.getDepartmentId(),
                hospitalId);

        doctor.setUserId(request.getUserId());
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setLicenseNumber(request.getLicenseNumber().trim());
        doctor.setSpecialization(request.getSpecialization().trim());
        doctor.setQualification(request.getQualification());
        doctor.setExperienceYears(request.getExperienceYears());
        doctor.setConsultationFee(request.getConsultationFee());

        return new DoctorResponse(
                doctorRepository.save(doctor));
    }

    public void deleteDoctor(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        doctorRepository.delete(findDoctor(id, hospitalId));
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

        if (user.getRole() != Role.DOCTOR) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Linked user must have the DOCTOR role");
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

    private Doctor findDoctor(Long id, Long hospitalId) {

        return doctorRepository.findByIdAndHospitalId(id, hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Doctor not found"));
    }
}