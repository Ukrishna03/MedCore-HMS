package com.medcore.hms.hospital.dto;

import java.time.LocalDateTime;

public class HospitalResponse {

    private Long id;
    private String name;
    private String registrationNumber;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String status;
    private LocalDateTime createdAt;

    public HospitalResponse() {
    }

    public HospitalResponse(Long id, String name, String registrationNumber,
            String contactEmail, String contactPhone, String address,
            String status, LocalDateTime createdAt) {

        this.id = id;
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.address = address;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public String getAddress() {
        return address;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
