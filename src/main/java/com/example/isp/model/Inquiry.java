package com.example.isp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inquiries")
public class Inquiry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String mobile;
    private String email;
    private String address;
    private String status; // "Open", "Closed"
    private LocalDateTime date;

    // --- 1. NEW FIELD FOR OTP (NOT SAVED IN DB) ---
    @Transient
    private String otp;

    // --- CONSTRUCTOR (Sets Defaults) ---
    public Inquiry() {
        this.date = LocalDateTime.now(); // Auto-set Date
        this.status = "Open";            // Auto-set Status
    }

    public Inquiry(String name, String mobile, String email, String address) {
        this.name = name;
        this.mobile = mobile;
        this.email = email;
        this.address = address;
        this.date = LocalDateTime.now();
        this.status = "Open";
    }

    // --- GETTERS AND SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    // --- 2. GETTER & SETTER FOR OTP ---
    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}