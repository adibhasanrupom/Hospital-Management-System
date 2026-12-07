package com.hospital.model;

import jakarta.persistence.*;

// Doctor is a Person and each doctor belongs to one Department
@Entity
@Table(name = "doctors")
public class Doctor extends Person {

    private String specialization;
    private Double fee;

    @ManyToOne
    private Department department;

    @Override
    public String getRole() {
        return "Doctor";
    }

    // POLYMORPHISM: same method name as Person, but doctor shows different text
    @Override
    public String getInfo() {
        return "Dr. " + getName() + " - " + specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public Double getFee() {
        return fee;
    }

    public void setFee(Double fee) {
        this.fee = fee;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
