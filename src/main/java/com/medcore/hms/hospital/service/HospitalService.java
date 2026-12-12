package com.medcore.hms.hospital.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.medcore.hms.hospital.dto.HospitalRequest;
import com.medcore.hms.hospital.dto.HospitalResponse;
import com.medcore.hms.hospital.entity.Hospital;
import com.medcore.hms.hospital.repository.HospitalRepository;

@Service
public class HospitalService {

    @Autowired
    private HospitalRepository hospitalRepository;

    public HospitalResponse addHospital(HospitalRequest request) {

        if (hospitalRepository.existsByRegistrationNumber(
                request.getRegistrationNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Registration number already exists");
        }

        Hospital hospital = new Hospital();

        hospital.setName(request.getName());
        hospital.setRegistrationNumber(request.getRegistrationNumber());
        hospital.setContactEmail(request.getContactEmail());
        hospital.setContactPhone(request.getContactPhone());
        hospital.setAddress(request.getAddress());
        hospital.setStatus("ACTIVE");

        Hospital savedHospital = hospitalRepository.save(hospital);

        return convertToResponse(savedHospital);
    }

    public List<HospitalResponse> getAllHospitals() {
        return hospitalRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public HospitalResponse getHospitalById(Long id) {
        Hospital hospital = findHospital(id);
        return convertToResponse(hospital);
    }

    public HospitalResponse updateHospital(Long id, HospitalRequest request) {

        Hospital hospital = findHospital(id);

        if (hospitalRepository.existsByRegistrationNumberAndIdNot(
                request.getRegistrationNumber(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Registration number already exists");
        }

        hospital.setName(request.getName());
        hospital.setRegistrationNumber(request.getRegistrationNumber());
        hospital.setContactEmail(request.getContactEmail());
        hospital.setContactPhone(request.getContactPhone());
        hospital.setAddress(request.getAddress());

        Hospital updatedHospital = hospitalRepository.save(hospital);

        return convertToResponse(updatedHospital);
    }

    @Transactional
    public void deleteHospital(Long id) {

        Hospital hospital = findHospital(id);

        hospitalRepository.delete(hospital);
    }

    private Hospital findHospital(Long id) {
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hospital not found"));
    }

    private HospitalResponse convertToResponse(Hospital hospital) {
        return new HospitalResponse(
                hospital.getId(),
                hospital.getName(),
                hospital.getRegistrationNumber(),
                hospital.getContactEmail(),
                hospital.getContactPhone(),
                hospital.getAddress(),
                hospital.getStatus(),
                hospital.getCreatedAt()
        );
    }
}
