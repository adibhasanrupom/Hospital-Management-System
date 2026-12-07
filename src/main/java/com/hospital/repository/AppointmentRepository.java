package com.hospital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // all appointments of one patient
    List<Appointment> findByPatientId(Long patientId);
}
