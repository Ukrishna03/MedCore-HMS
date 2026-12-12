package com.medcore.hms.doctor.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.medcore.hms.doctor.dto.DoctorRequest;
import com.medcore.hms.doctor.dto.DoctorResponse;
import com.medcore.hms.doctor.service.DoctorService;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping
    public ResponseEntity<DoctorResponse> createDoctor(
            @Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.createDoctor(request));
    }

    @GetMapping
    public ResponseEntity<List<DoctorResponse>> getAllDoctors(
            @RequestParam Long hospitalId) {
        return ResponseEntity.ok(
                doctorService.getAllDoctors(hospitalId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> getDoctorById(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        return ResponseEntity.ok(
                doctorService.getDoctorById(id, hospitalId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DoctorResponse> updateDoctor(
            @PathVariable Long id,
            @RequestParam Long hospitalId,
            @Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.ok(
                doctorService.updateDoctor(id, hospitalId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        doctorService.deleteDoctor(id, hospitalId);
        return ResponseEntity.noContent().build();
    }
}
