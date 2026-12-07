package com.hospital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hospital.model.Bill;

public interface BillRepository extends JpaRepository<Bill, Long> {

    // bills of one patient (bill -> appointment -> patient -> id)
    List<Bill> findByAppointmentPatientId(Long patientId);

    long countByStatus(String status);
}
