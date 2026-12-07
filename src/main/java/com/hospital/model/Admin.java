package com.hospital.model;

import jakarta.persistence.*;

// Admin is a Person, so it gets id, name, phone, email from the parent class
@Entity
@Table(name = "admins")
public class Admin extends Person {

    private String username;
    private String password;

    @Override
    public String getRole() {
        return "Admin";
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
}
