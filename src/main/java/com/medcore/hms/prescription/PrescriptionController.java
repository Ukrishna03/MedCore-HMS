package com.medcore.hms.prescription;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService service;

    public PrescriptionController(PrescriptionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Prescription> create(
            @Valid @RequestBody PrescriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<Prescription>> getByPatient(
            @RequestParam Long hospitalId,
            @RequestParam Long patientId) {
        return ResponseEntity.ok(service.getByPatient(hospitalId, patientId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prescription> getById(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        return ResponseEntity.ok(service.getById(id, hospitalId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        service.delete(id, hospitalId);
        return ResponseEntity.noContent().build();
    }
}
