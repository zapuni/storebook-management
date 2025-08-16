package com.storebook.model;

import java.time.LocalDate;

public class Customer {
    private String id;
    private String fullName;
    private LocalDate dob;
    private String phone;
    private String email;
    private String note;

    private String customId;

    public Customer() {}

    public Customer(String fullName, LocalDate dob, String phone, String email, String note) {
        this.fullName = fullName;
        this.dob = dob;
        this.phone = phone;
        this.email = email;
        this.note = note;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        this.customId = String.format("CUST%06d", Integer.parseInt(id));
    }

    public String getCustomId() {
        return customId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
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

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
