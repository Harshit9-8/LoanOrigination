package com.newgen.lending.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Customer {

    private long customerId;
    private Long branchId;

    private String fullName;
    private LocalDate dateOfBirth;
    private String mobile;
    private String address;
    private String kycDetails;
    private LocalDateTime createdAt;

    // Default constructor
    public Customer() {
    }

    // Constructor for new customer
    public Customer(String fullName,
                    LocalDate dateOfBirth,
                    String mobile,
                    String address,
                    String kycDetails) {

        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.mobile = mobile;
        this.address = address;
        this.kycDetails = kycDetails;
    }

    // Customer ID
    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    // Branch ID
    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    // Full Name
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // Date of Birth
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    // Mobile
    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    // Address
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // KYC Details
    public String getKycDetails() {
        return kycDetails;
    }

    public void setKycDetails(String kycDetails) {
        this.kycDetails = kycDetails;
    }

    // Created At
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Customer {" +
                "customerId=" + customerId +
                ", branchId=" + branchId +
                ", fullName='" + fullName + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", mobile='" + mobile + '\'' +
                ", address='" + address + '\'' +
                ", kycDetails='" + kycDetails + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}