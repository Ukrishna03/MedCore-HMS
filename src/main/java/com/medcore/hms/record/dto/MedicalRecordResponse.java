package com.medcore.hms.record.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.medcore.hms.record.entity.MedicalRecord;
import com.medcore.hms.record.entity.MedicalRecordType;

public class MedicalRecordResponse {

    private Long id;
    private Long hospitalId;
    private Long patientId;
    private Long doctorId;
    private MedicalRecordType recordType;
    private String title;
    private String notes;
    private LocalDate recordDate;
    private LocalDateTime createdAt;

    public MedicalRecordResponse(MedicalRecord record) {
        this.id = record.getId();
        this.hospitalId = record.getHospitalId();
        this.patientId = record.getPatientId();
        this.doctorId = record.getDoctorId();
        this.recordType = record.getRecordType();
        this.title = record.getTitle();
        this.notes = record.getNotes();
        this.recordDate = record.getRecordDate();
        this.createdAt = record.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public MedicalRecordType getRecordType() {
        return recordType;
    }

    public String getTitle() {
        return title;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
