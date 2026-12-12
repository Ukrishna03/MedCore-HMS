package com.medcore.hms.prescription;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.hospital.repository.HospitalRepository;
import com.medcore.hms.patient.repository.PatientRepository;
import com.medcore.hms.doctor.repository.DoctorRepository;
import com.medcore.hms.appointment.repository.AppointmentRepository;
import com.medcore.hms.user.entity.Role;
import com.medcore.hms.user.entity.User;
import com.medcore.hms.user.repository.UserRepository;

@Service
@Transactional
public class PrescriptionService {

    private final PrescriptionRepository repository;
    private final HospitalRepository hospitalRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public PrescriptionService(
            PrescriptionRepository repository,
            HospitalRepository hospitalRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository,
            UserRepository userRepository) {

        this.repository = repository;
        this.hospitalRepository = hospitalRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    public Prescription create(PrescriptionRequest request) {

        validateHospitalAccess(request.getHospitalId());
        validate(request);

        Prescription prescription = new Prescription();
        prescription.setHospitalId(request.getHospitalId());
        prescription.setPatientId(request.getPatientId());
        prescription.setDoctorId(request.getDoctorId());
        prescription.setAppointmentId(request.getAppointmentId());
        prescription.setMedicines(request.getMedicines());
        prescription.setInstructions(request.getInstructions());
        prescription.setPrescriptionDate(request.getPrescriptionDate());

        return repository.save(prescription);
    }

    @Transactional(readOnly = true)
    public List<Prescription> getByPatient(Long hospitalId, Long patientId) {

        validateHospitalAccess(hospitalId);

        if (patientRepository.findByIdAndHospitalId(
                patientId, hospitalId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Patient not found");
        }

        return repository.findAllByHospitalIdAndPatientId(
                hospitalId, patientId);
    }

    @Transactional(readOnly = true)
    public Prescription getById(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return repository.findByIdAndHospitalId(id, hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Prescription not found"));
    }

    public void delete(Long id, Long hospitalId) {
        repository.delete(getById(id, hospitalId));
    }

    private void validateHospitalAccess(Long hospitalId) {

        if (hospitalId == null ||
                !hospitalRepository.existsById(hospitalId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Hospital not found");
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getName() == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        User currentUser = userRepository.findByEmail(
                authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User not found"));

        if (currentUser.getRole() != Role.SUPER_ADMIN) {

            if (currentUser.getHospitalId() == null ||
                    !currentUser.getHospitalId().equals(hospitalId)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You do not have access to this hospital");
            }
        }
    }

    private void validate(PrescriptionRequest request) {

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

        if (request.getAppointmentId() != null) {

            var appointment = appointmentRepository.findByIdAndHospitalId(
                    request.getAppointmentId(), hospitalId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Appointment not found"));

            if (!appointment.getPatientId().equals(request.getPatientId()) ||
                    !appointment.getDoctorId().equals(request.getDoctorId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Appointment must belong to the selected patient and doctor");
            }
        }
    }
}
