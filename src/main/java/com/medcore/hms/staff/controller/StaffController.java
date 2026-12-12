package com.medcore.hms.staff.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.medcore.hms.staff.dto.StaffRequest;
import com.medcore.hms.staff.dto.StaffResponse;
import com.medcore.hms.staff.service.StaffService;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    public ResponseEntity<StaffResponse> createStaff(
            @Valid @RequestBody StaffRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffService.createStaff(request));
    }

    @GetMapping
    public ResponseEntity<List<StaffResponse>> getAllStaff(
            @RequestParam Long hospitalId) {
        return ResponseEntity.ok(
                staffService.getAllStaff(hospitalId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StaffResponse> getStaffById(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        return ResponseEntity.ok(
                staffService.getStaffById(id, hospitalId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StaffResponse> updateStaff(
            @PathVariable Long id,
            @RequestParam Long hospitalId,
            @Valid @RequestBody StaffRequest request) {
        return ResponseEntity.ok(
                staffService.updateStaff(id, hospitalId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStaff(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        staffService.deleteStaff(id, hospitalId);
        return ResponseEntity.noContent().build();
    }
}
