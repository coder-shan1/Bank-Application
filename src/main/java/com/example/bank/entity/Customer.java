package com.example.bank.entity;

import java.time.Instant;                          // NEW: type for createdAt

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;             // NEW: lifecycle callback annotation
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    // NEW: phone is optional, so it is nullable (the default)
    private String phone;

    // NEW: stores only the hash, never the plain password. NOT NULL in the DB
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // NEW: set automatically on first save, and never updated afterwards
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Customer() {
        // required by JPA
    }

    // CHANGED: constructor now takes phone and passwordHash too
    public Customer(String name, String email, String phone, String passwordHash) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
    }

    // NEW: runs just before the INSERT; fills createdAt automatically
    // (my provisional choice, you still owe me your reasoning on this)
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // NEW: phone getter and setter
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    // NEW: getter only, plus a deliberately named change method (see setter answer above)
    public String getPasswordHash() { return passwordHash; }
    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
    }

    // NEW: getter only, no setter
    public Instant getCreatedAt() { return createdAt; }
}