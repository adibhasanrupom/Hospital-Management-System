package com.hospital.model;

import jakarta.persistence.*;

// ABSTRACTION: Person is an abstract class, we cannot create a plain Person object.
// INHERITANCE: Admin, Doctor and Patient extend this class so they share id, name, phone and email.
@MappedSuperclass
public abstract class Person {

    // ENCAPSULATION: fields are private, we use getters and setters
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phone;
    private String email;

    // each child class must write its own role (POLYMORPHISM)
    public abstract String getRole();

    // child classes can override this method
    public String getInfo() {
        return name + " (" + getRole() + ")";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
