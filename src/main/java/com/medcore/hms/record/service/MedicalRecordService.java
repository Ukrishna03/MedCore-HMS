package com.medcore.hms.record.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.record.dto.MedicalRecordRequest;
import com.medcore.hms.record.dto.MedicalRecordResponse;
import com.medcore.hms.record.entity.MedicalRecord;
import com.medcore.hms.record.repository.MedicalRecordRepository;
import com.medcore.hms.hospital.repository.HospitalRepository;
import com.medcore.hms.patient.repository.PatientRepository;
import com.medcore.hms.doctor.repository.DoctorRepository;
import com.medcore.hms.user.entity.Role;
import com.medcore.hms.user.entity.User;
import com.medcore.hms.user.repository.UserRepository;

@Service
@Transactional
public class MedicalRecordService {

    private final MedicalRecordRepository recordRepository;
    private final HospitalRepository hospitalRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public MedicalRecordService(
            MedicalRecordRepository recordRepository,
            HospitalRepository hospitalRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            UserRepository userRepository) {

        this.recordRepository = recordRepository;
        this.hospitalRepository = hospitalRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    public MedicalRecordResponse create(MedicalRecordRequest request) {

        validateHospitalAccess(request.getHospitalId());
        validateReferences(request);

        MedicalRecord record = new MedicalRecord();
        applyRequest(record, request);

        return new MedicalRecordResponse(
                recordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getByPatient(
            Long hospitalId, Long patientId) {

        validateHospitalAccess(hospitalId);
        validatePatient(hospitalId, patientId);

        return recordRepository
                .findAllByHospitalIdAndPatientId(hospitalId, patientId)
                .stream()
                .map(MedicalRecordResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public MedicalRecordResponse getById(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return new MedicalRecordResponse(
                findRecord(id, hospitalId));
    }

    public MedicalRecordResponse update(
            Long id, Long hospitalId, MedicalRecordRequest request) {

        validateHospitalAccess(hospitalId);

        if (request.getHospitalId() == null
                || !hospitalId.equals(request.getHospitalId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hospital ID cannot be changed");
        }

        MedicalRecord record = findRecord(id, hospitalId);

        validateReferences(request);
        applyRequest(record, request);

        return new MedicalRecordResponse(
                recordRepository.save(record));
    }

    public void delete(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        recordRepository.delete(findRecord(id, hospitalId));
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

    private void applyRequest(
            MedicalRecord record,
            MedicalRecordRequest request) {

        record.setHospitalId(request.getHospitalId());
        record.setPatientId(request.getPatientId());
        record.setDoctorId(request.getDoctorId());
        record.setRecordType(request.getRecordType());
        record.setTitle(request.getTitle().trim());
        record.setNotes(request.getNotes());
        record.setRecordDate(request.getRecordDate());
    }

    private void validateReferences(MedicalRecordRequest request) {

        Long hospitalId = request.getHospitalId();

        validatePatient(hospitalId, request.getPatientId());

        if (request.getDoctorId() != null
                && doctorRepository.findByIdAndHospitalId(
                        request.getDoctorId(), hospitalId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Doctor not found in this hospital");
        }
    }

    private void validatePatient(Long hospitalId, Long patientId) {

        if (patientRepository.findByIdAndHospitalId(
                patientId, hospitalId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Patient not found in this hospital");
        }
    }

    private MedicalRecord findRecord(Long id, Long hospitalId) {

        return recordRepository.findByIdAndHospitalId(id, hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medical record not found"));
    }
}
