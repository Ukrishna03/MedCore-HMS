package com.medcore.hms.staff.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.medcore.hms.staff.entity.Staff;

public class StaffResponse {

    private Long id;
    private Long hospitalId;
    private Long userId;
    private Long departmentId;
    private String employeeCode;
    private String designation;
    private String employmentType;
    private LocalDate joiningDate;
    private String status;
    private LocalDateTime createdAt;

    public StaffResponse(Staff staff) {
        this.id = staff.getId();
        this.hospitalId = staff.getHospitalId();
        this.userId = staff.getUserId();
        this.departmentId = staff.getDepartmentId();
        this.employeeCode = staff.getEmployeeCode();
        this.designation = staff.getDesignation();
        this.employmentType = staff.getEmploymentType();
        this.joiningDate = staff.getJoiningDate();
        this.status = staff.getStatus();
        this.createdAt = staff.getCreatedAt();
    }

    public Long getId() { return id; }
    public Long getHospitalId() { return hospitalId; }
    public Long getUserId() { return userId; }
    public Long getDepartmentId() { return departmentId; }
    public String getEmployeeCode() { return employeeCode; }
    public String getDesignation() { return designation; }
    public String getEmploymentType() { return employmentType; }
    public LocalDate getJoiningDate() { return joiningDate; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
