package com.medcore.hms.appointment.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.appointment.dto.AppointmentRequest;
import com.medcore.hms.appointment.dto.AppointmentResponse;
import com.medcore.hms.appointment.entity.Appointment;
import com.medcore.hms.appointment.entity.AppointmentStatus;
import com.medcore.hms.appointment.repository.AppointmentRepository;
import com.medcore.hms.department.repository.DepartmentRepository;
import com.medcore.hms.doctor.repository.DoctorRepository;
import com.medcore.hms.hospital.repository.HospitalRepository;
import com.medcore.hms.patient.repository.PatientRepository;
import com.medcore.hms.user.entity.Role;
import com.medcore.hms.user.entity.User;
import com.medcore.hms.user.repository.UserRepository;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final HospitalRepository hospitalRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            HospitalRepository hospitalRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            DepartmentRepository departmentRepository,
            UserRepository userRepository) {

        this.appointmentRepository = appointmentRepository;
        this.hospitalRepository = hospitalRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    public AppointmentResponse create(AppointmentRequest request) {

        validateHospitalAccess(request.getHospitalId());
        validateReferences(request);

        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment date cannot be in the past");
        }

        checkAvailability(request, null);

        Appointment appointment = new Appointment();
        appointment.setHospitalId(request.getHospitalId());
        appointment.setPatientId(request.getPatientId());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setDepartmentId(request.getDepartmentId());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        return new AppointmentResponse(
                appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAll(Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return appointmentRepository.findAllByHospitalId(hospitalId)
                .stream()
                .map(AppointmentResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getById(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return new AppointmentResponse(
                findAppointment(id, hospitalId));
    }

    public AppointmentResponse update(
            Long id, Long hospitalId, AppointmentRequest request) {

        validateHospitalAccess(hospitalId);

        if (request.getHospitalId() == null
                || !hospitalId.equals(request.getHospitalId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hospital ID cannot be changed");
        }

        Appointment appointment = findAppointment(id, hospitalId);

        validateReferences(request);

        if (request.getAppointmentDate().isBefore(LocalDate.now())
                && !request.getAppointmentDate().equals(
                        appointment.getAppointmentDate())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment date cannot be changed to a past date");
        }

        AppointmentStatus newStatus = request.getStatus() != null
                ? request.getStatus()
                : appointment.getStatus();

        if (newStatus != AppointmentStatus.CANCELLED
                && !request.getAppointmentDate().isBefore(LocalDate.now())) {

            checkAvailability(request, id);
        }

        appointment.setPatientId(request.getPatientId());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setDepartmentId(request.getDepartmentId());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
        appointment.setStatus(newStatus);

        return new AppointmentResponse(
                appointmentRepository.save(appointment));
    }

    public void delete(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        Appointment appointment = findAppointment(id, hospitalId);

        appointmentRepository.delete(appointment);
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

    private Appointment findAppointment(Long id, Long hospitalId) {

        return appointmentRepository.findByIdAndHospitalId(id, hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"));
    }

    private void validateReferences(AppointmentRequest request) {

        Long hospitalId = request.getHospitalId();

        if (patientRepository.findByIdAndHospitalId(
                request.getPatientId(), hospitalId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Patient not found in this hospital");
        }

        if (doctorRepository.findByIdAndHospitalId(
                request.getDoctorId(), hospitalId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Doctor not found in this hospital");
        }

        if (request.getDepartmentId() != null
                && departmentRepository.findByIdAndHospitalId(
                        request.getDepartmentId(), hospitalId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Department not found in this hospital");
        }
    }

    private void checkAvailability(
            AppointmentRequest request, Long currentId) {

        boolean doctorBusy;
        boolean patientBusy;

        if (currentId == null) {

            doctorBusy = appointmentRepository
                    .existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                            request.getDoctorId(),
                            request.getAppointmentDate(),
                            request.getAppointmentTime(),
                            AppointmentStatus.CANCELLED);

            patientBusy = appointmentRepository
                    .existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                            request.getPatientId(),
                            request.getAppointmentDate(),
                            request.getAppointmentTime(),
                            AppointmentStatus.CANCELLED);

        } else {

            doctorBusy = appointmentRepository
                    .existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNotAndIdNot(
                            request.getDoctorId(),
                            request.getAppointmentDate(),
                            request.getAppointmentTime(),
                            AppointmentStatus.CANCELLED,
                            currentId);

            patientBusy = appointmentRepository
                    .existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNotAndIdNot(
                            request.getPatientId(),
                            request.getAppointmentDate(),
                            request.getAppointmentTime(),
                            AppointmentStatus.CANCELLED,
                            currentId);
        }

        if (doctorBusy) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Doctor already has an appointment at this time");
        }

        if (patientBusy) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Patient already has an appointment at this time");
        }
    }
}