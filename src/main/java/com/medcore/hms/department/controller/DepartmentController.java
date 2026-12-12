package com.medcore.hms.department.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.medcore.hms.department.dto.DepartmentRequest;
import com.medcore.hms.department.dto.DepartmentResponse;
import com.medcore.hms.department.service.DepartmentService;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(departmentService.createDepartment(request));
    }

    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> getAllDepartments(
            @RequestParam Long hospitalId) {
        return ResponseEntity.ok(
                departmentService.getAllDepartments(hospitalId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        return ResponseEntity.ok(
                departmentService.getDepartmentById(id, hospitalId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponse> updateDepartment(
            @PathVariable Long id,
            @RequestParam Long hospitalId,
            @Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.ok(
                departmentService.updateDepartment(id, hospitalId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        departmentService.deleteDepartment(id, hospitalId);
        return ResponseEntity.noContent().build();
    }
}
