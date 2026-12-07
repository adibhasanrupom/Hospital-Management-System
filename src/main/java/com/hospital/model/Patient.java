package com.hospital.model;

import jakarta.persistence.*;

// Patient is also a Person. Patient can login to the user panel.
@Entity
@Table(name = "patients")
public class Patient extends Person {

    @Column(unique = true)
    private String username;
    private String password;
    private Integer age;
    private String gender;
    private String address;

    @Override
    public String getRole() {
        return "Patient";
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
