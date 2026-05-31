package com.example.isp.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Relationship to User Login ---
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    private String fullName;
    private String fatherName;
    private String mobileNumber;
    private String aadharNumber;
    private String email;


    private String address;

    // --- NEW FIELD: Store readable password here ---
    private String plainPassword;

    // --- THE FIX: Changed from 'Plan' object to simple 'String' ---
    // Now it can save "Silver Plan" directly!
    private String currentPlan;

    private String status;

    // In Customer.java
    @Column(columnDefinition = "double precision default 0.0")
    private Double walletBalance = 0.0;

    // Getter and Setter
    public Double getWalletBalance() { return walletBalance; }
    public void setWalletBalance(Double walletBalance) { this.walletBalance = walletBalance; }

    // ... existing fields ...

    private String planPurchaseDate; // e.g., "2023-01-15"
    private String planExpiryDate;   // e.g., "2023-02-15"

    // --- NEW FEATURES ADDED HERE ---
    @Column(name = "registration_date")
    private java.time.LocalDate registrationDate; // Maps cleanly to your front-end date calendar string

    @Column(name = "portal_user_id", unique = true)
    private Integer portalUserId;                 // Enforces unique integer format for tracking IDs

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public Integer getPortalUserId() {
        return portalUserId;
    }



    public void setPortalUserId(Integer portalUserId) {
        this.portalUserId = portalUserId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getters and Setters
    public String getPlanPurchaseDate() { return planPurchaseDate; }
    public void setPlanPurchaseDate(String planPurchaseDate) { this.planPurchaseDate = planPurchaseDate; }

    public String getPlanExpiryDate() { return planExpiryDate; }
    public void setPlanExpiryDate(String planExpiryDate) { this.planExpiryDate = planExpiryDate; }

    // --- CONSTRUCTORS ---
    public Customer() {}

    // --- GETTERS AND SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getAadharNumber() { return aadharNumber; }
    public void setAadharNumber(String aadharNumber) { this.aadharNumber = aadharNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    // --- THE FIX: Updated Getter/Setter to use String ---
    public String getCurrentPlan() { return currentPlan; }
    public void setCurrentPlan(String currentPlan) { this.currentPlan = currentPlan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPlainPassword() {
        return plainPassword;
    }

    public void setPlainPassword(String plainPassword) {
        this.plainPassword = plainPassword;
    }
}



