package com.newgen.lending.model;

import java.time.LocalDateTime;

public class Branch {

    private long branchId;
    private String branchCode;
    private String branchName;
    private String address;
    private String city;
    private boolean active;
    private LocalDateTime createdAt;

    // Constructor for creating a branch
    public Branch(
            String branchCode,
            String branchName,
            String address,
            String city) {

        this.branchCode = branchCode;
        this.branchName = branchName;
        this.address = address;
        this.city = city;
    }

    // Constructor for retrieving a branch
    public Branch(
            long branchId,
            String branchCode,
            String branchName,
            String address,
            String city,
            boolean active,
            LocalDateTime createdAt) {

        this.branchId = branchId;
        this.branchCode = branchCode;
        this.branchName = branchName;
        this.address = address;
        this.city = city;
        this.active = active;
        this.createdAt = createdAt;
    }

    public long getBranchId() {
        return branchId;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public String getBranchName() {
        return branchName;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setBranchId(long branchId) {
        this.branchId = branchId;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }
    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {

        return "\nBranch ID: " + branchId
                + "\nBranch Code: " + branchCode
                + "\nBranch Name: " + branchName
                + "\nAddress: " + address
                + "\nCity: " + city
                + "\nStatus: " + (active ? "ACTIVE" : "INACTIVE")
                + "\nCreated At: " + createdAt;
    }
}
