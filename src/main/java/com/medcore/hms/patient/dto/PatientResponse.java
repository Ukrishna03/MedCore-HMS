package com.medcore.hms.patient.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.medcore.hms.patient.entity.Patient;

public class PatientResponse {

    private Long id;
    private String patientCode;
    private Long hospitalId;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String bloodGroup;
    private String phone;
    private String email;
    private String address;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private LocalDateTime createdAt;

    public PatientResponse(Patient patient) {

        this.id = patient.getId();
        this.patientCode = patient.getPatientCode();
        this.hospitalId = patient.getHospitalId();
        this.fullName = patient.getFullName();
        this.dateOfBirth = patient.getDateOfBirth();
        this.gender = patient.getGender();
        this.bloodGroup = patient.getBloodGroup();
        this.phone = patient.getPhone();
        this.email = patient.getEmail();
        this.address = patient.getAddress();
        this.emergencyContactName = patient.getEmergencyContactName();
        this.emergencyContactPhone = patient.getEmergencyContactPhone();
        this.createdAt = patient.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getPatientCode() {
        return patientCode;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
