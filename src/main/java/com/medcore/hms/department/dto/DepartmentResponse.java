package com.medcore.hms.department.dto;

import java.time.LocalDateTime;

import com.medcore.hms.department.entity.Department;

public class DepartmentResponse {

    private Long id;
    private Long hospitalId;
    private String name;
    private String description;
    private String status;
    private LocalDateTime createdAt;

    public DepartmentResponse(Department department) {
        this.id = department.getId();
        this.hospitalId = department.getHospitalId();
        this.name = department.getName();
        this.description = department.getDescription();
        this.status = department.getStatus();
        this.createdAt = department.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
