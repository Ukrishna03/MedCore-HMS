package com.medcore.hms.hospital.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.medcore.hms.hospital.dto.HospitalRequest;
import com.medcore.hms.hospital.dto.HospitalResponse;
import com.medcore.hms.hospital.service.HospitalService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/hospitals")
public class HospitalController {

    @Autowired
    private HospitalService hospitalService;

    @PostMapping
    public ResponseEntity<HospitalResponse> addHospital(
            @Valid @RequestBody HospitalRequest request) {

        HospitalResponse response = hospitalService.addHospital(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<HospitalResponse>> getAllHospitals() {

        List<HospitalResponse> hospitals =
                hospitalService.getAllHospitals();

        return ResponseEntity.ok(hospitals);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HospitalResponse> getHospitalById(
            @PathVariable Long id) {

        HospitalResponse response = hospitalService.getHospitalById(id);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HospitalResponse> updateHospital(
            @PathVariable Long id,
            @Valid @RequestBody HospitalRequest request) {

        HospitalResponse response =
                hospitalService.updateHospital(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHospital(@PathVariable Long id) {

        hospitalService.deleteHospital(id);

        return ResponseEntity.noContent().build();
    }
}
