package com.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Patient findByUsernameAndPassword(String username, String password);

    Patient findByUsername(String username);
}
