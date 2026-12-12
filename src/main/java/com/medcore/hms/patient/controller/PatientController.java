package com.medcore.hms.patient.controller;

import com.medcore.hms.patient.dto.PatientRequest;
import com.medcore.hms.patient.dto.PatientResponse;
import com.medcore.hms.patient.service.PatientService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    public ResponseEntity<PatientResponse> createPatient(
            @Valid @RequestBody PatientRequest request) {

        PatientResponse response =
                patientService.createPatient(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<PatientResponse>> getAllPatients(
            @RequestParam Long hospitalId) {

        return ResponseEntity.ok(
                patientService.getAllPatients(hospitalId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResponse> getPatientById(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {

        return ResponseEntity.ok(
                patientService.getPatientById(id, hospitalId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientResponse> updatePatient(
            @PathVariable Long id,
            @RequestParam Long hospitalId,
            @Valid @RequestBody PatientRequest request) {

        return ResponseEntity.ok(
                patientService.updatePatient(
                        id, hospitalId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {

        patientService.deletePatient(id, hospitalId);

        return ResponseEntity.noContent().build();
    }
}
