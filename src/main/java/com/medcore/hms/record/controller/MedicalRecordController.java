package com.medcore.hms.record.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.medcore.hms.record.dto.MedicalRecordRequest;
import com.medcore.hms.record.dto.MedicalRecordResponse;
import com.medcore.hms.record.service.MedicalRecordService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService recordService;

    public MedicalRecordController(MedicalRecordService recordService) {
        this.recordService = recordService;
    }

    @PostMapping
    public ResponseEntity<MedicalRecordResponse> create(
            @Valid @RequestBody MedicalRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recordService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<MedicalRecordResponse>> getByPatient(
            @RequestParam Long hospitalId,
            @RequestParam Long patientId) {
        return ResponseEntity.ok(
                recordService.getByPatient(hospitalId, patientId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecordResponse> getById(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        return ResponseEntity.ok(recordService.getById(id, hospitalId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalRecordResponse> update(
            @PathVariable Long id,
            @RequestParam Long hospitalId,
            @Valid @RequestBody MedicalRecordRequest request) {
        return ResponseEntity.ok(
                recordService.update(id, hospitalId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        recordService.delete(id, hospitalId);
        return ResponseEntity.noContent().build();
    }
}
