package com.medcore.hms.appointment.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medcore.hms.appointment.entity.Appointment;
import com.medcore.hms.appointment.entity.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findAllByHospitalId(Long hospitalId);

    Optional<Appointment> findByIdAndHospitalId(Long id, Long hospitalId);

    List<Appointment> findAllByDoctorIdAndAppointmentDate(
            Long doctorId, LocalDate appointmentDate);

    List<Appointment> findAllByPatientId(Long patientId);

    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
            Long doctorId, LocalDate date, LocalTime time,
            AppointmentStatus status);

    boolean existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
            Long patientId, LocalDate date, LocalTime time,
            AppointmentStatus status);

    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNotAndIdNot(
            Long doctorId, LocalDate date, LocalTime time,
            AppointmentStatus status, Long id);

    boolean existsByPatientIdAndAppointmentDateAndAppointmentTimeAndStatusNotAndIdNot(
            Long patientId, LocalDate date, LocalTime time,
            AppointmentStatus status, Long id);
}
