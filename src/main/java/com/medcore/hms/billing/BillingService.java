package com.medcore.hms.billing;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.appointment.repository.AppointmentRepository;
import com.medcore.hms.hospital.repository.HospitalRepository;
import com.medcore.hms.patient.repository.PatientRepository;
import com.medcore.hms.user.entity.Role;
import com.medcore.hms.user.entity.User;
import com.medcore.hms.user.repository.UserRepository;

@Service
@Transactional
public class BillingService {

    private final InvoiceRepository invoiceRepository;
    private final HospitalRepository hospitalRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public BillingService(
            InvoiceRepository invoiceRepository,
            HospitalRepository hospitalRepository,
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository,
            UserRepository userRepository) {

        this.invoiceRepository = invoiceRepository;
        this.hospitalRepository = hospitalRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    public Invoice create(InvoiceRequest request) {

        validateHospitalAccess(request.getHospitalId());

        var patient = patientRepository.findByIdAndHospitalId(
                request.getPatientId(), request.getHospitalId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient not found in this hospital"));

        if (request.getAppointmentId() != null) {

            var appointment = appointmentRepository.findByIdAndHospitalId(
                    request.getAppointmentId(), request.getHospitalId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Appointment not found"));

            if (!appointment.getPatientId().equals(request.getPatientId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Appointment does not belong to this patient");
            }
        }

        Invoice invoice = new Invoice();
        invoice.setHospitalId(request.getHospitalId());
        invoice.setPatientId(patient.getId());
        invoice.setAppointmentId(request.getAppointmentId());
        invoice.setInvoiceNumber(
                "INV-" + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase());
        invoice.setAmount(request.getAmount());
        invoice.setDueDate(request.getDueDate());
        invoice.setStatus("PENDING");

        return invoiceRepository.save(invoice);
    }

    @Transactional(readOnly = true)
    public List<Invoice> getByPatient(Long hospitalId, Long patientId) {

        validateHospitalAccess(hospitalId);

        if (patientRepository.findByIdAndHospitalId(
                patientId, hospitalId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Patient not found");
        }

        return invoiceRepository.findAllByHospitalIdAndPatientId(
                hospitalId, patientId);
    }

    @Transactional(readOnly = true)
    public Invoice getById(Long id, Long hospitalId) {

        validateHospitalAccess(hospitalId);

        return invoiceRepository.findByIdAndHospitalId(id, hospitalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found"));
    }

    public Invoice markAsPaid(Long id, Long hospitalId) {

        Invoice invoice = getById(id, hospitalId);

        if ("CANCELLED".equals(invoice.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cancelled invoice cannot be paid");
        }

        if ("PAID".equals(invoice.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invoice is already paid");
        }

        invoice.setStatus("PAID");

        return invoiceRepository.save(invoice);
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
}
