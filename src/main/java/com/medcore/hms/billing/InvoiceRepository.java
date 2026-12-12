package com.medcore.hms.billing;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findAllByHospitalIdAndPatientId(Long hospitalId, Long patientId);

    Optional<Invoice> findByIdAndHospitalId(Long id, Long hospitalId);
}
