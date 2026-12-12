package com.medcore.hms.patient.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.hospital.repository.HospitalRepository;
import com.medcore.hms.patient.dto.PatientRequest;
import com.medcore.hms.patient.dto.PatientResponse;
import com.medcore.hms.patient.entity.Patient;
import com.medcore.hms.patient.repository.PatientRepository;
import com.medcore.hms.user.entity.Role;
import com.medcore.hms.user.entity.User;
import com.medcore.hms.user.repository.UserRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;

    public PatientService(
            PatientRepository patientRepository,
            HospitalRepository hospitalRepository,
            UserRepository userRepository) {

        this.patientRepository = patientRepository;
        this.hospitalRepository = hospitalRepository;
        this.userRepository = userRepository;
    }

    public PatientResponse createPatient(PatientRequest request) {

        validateHospitalAccess(request.getHospitalId());

        Patient patient = new Patient();

        patient.setPatientCode(
                "PAT-" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase());

        updatePatientDetails(patient, request);

        Patient savedPatient = patientRepository.save(patient);

        return new PatientResponse(savedPatient);
    }

    public List<PatientResponse> getAllPatients(Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return patientRepository.findAllByHospitalId(hospitalId)
                .stream()
                .map(PatientResponse::new)
                .toList();
    }

    public PatientResponse getPatientById(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        Patient patient = findPatient(id, hospitalId);

        return new PatientResponse(patient);
    }

    public PatientResponse updatePatient(
            Long id,
            Long hospitalId,
            PatientRequest request) {

        validateHospitalAccess(hospitalId);

        if (!hospitalId.equals(request.getHospitalId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hospital ID mismatch");
        }

        Patient patient = findPatient(id, hospitalId);

        updatePatientDetails(patient, request);

        Patient updatedPatient = patientRepository.save(patient);

        return new PatientResponse(updatedPatient);
    }

    public void deletePatient(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        Patient patient = findPatient(id, hospitalId);

        patientRepository.delete(patient);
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

    private Patient findPatient(Long id, Long hospitalId) {

        return patientRepository.findByIdAndHospitalId(id, hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Patient not found"));
    }

    private void updatePatientDetails(
            Patient patient,
            PatientRequest request) {

        patient.setHospitalId(request.getHospitalId());
        patient.setFullName(request.getFullName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender().trim().toUpperCase());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setPhone(request.getPhone());
        patient.setEmail(request.getEmail());
        patient.setAddress(request.getAddress());
        patient.setEmergencyContactName(
                request.getEmergencyContactName());
        patient.setEmergencyContactPhone(
                request.getEmergencyContactPhone());
    }
}