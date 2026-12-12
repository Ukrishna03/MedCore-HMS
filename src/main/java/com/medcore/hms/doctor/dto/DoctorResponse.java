package com.medcore.hms.doctor.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.medcore.hms.doctor.entity.Doctor;

public class DoctorResponse {

    private Long id;
    private Long hospitalId;
    private Long userId;
    private Long departmentId;
    private String licenseNumber;
    private String specialization;
    private String qualification;
    private Integer experienceYears;
    private BigDecimal consultationFee;
    private String status;
    private LocalDateTime createdAt;

    public DoctorResponse(Doctor doctor) {
        this.id = doctor.getId();
        this.hospitalId = doctor.getHospitalId();
        this.userId = doctor.getUserId();
        this.departmentId = doctor.getDepartmentId();
        this.licenseNumber = doctor.getLicenseNumber();
        this.specialization = doctor.getSpecialization();
        this.qualification = doctor.getQualification();
        this.experienceYears = doctor.getExperienceYears();
        this.consultationFee = doctor.getConsultationFee();
        this.status = doctor.getStatus();
        this.createdAt = doctor.getCreatedAt();
    }

    public Long getId() { return id; }
    public Long getHospitalId() { return hospitalId; }
    public Long getUserId() { return userId; }
    public Long getDepartmentId() { return departmentId; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getSpecialization() { return specialization; }
    public String getQualification() { return qualification; }
    public Integer getExperienceYears() { return experienceYears; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
