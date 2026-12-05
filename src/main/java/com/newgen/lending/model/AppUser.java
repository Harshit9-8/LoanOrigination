package com.newgen.lending.model;

public class AppUser {

    private long userId;

    private String username;
    private String fullName;
    private String passwordHash;

    private String role;
    private String designation;

    private Long branchId;
    private Long customerId;

    private boolean active;

    public AppUser(
            long userId,
            String username,
            String fullName,
            String passwordHash,
            String role,
            String designation,
            Long branchId,
            Long customerId,
            boolean active) {

        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.role = role;
        this.designation = designation;
        this.branchId = branchId;
        this.customerId = customerId;
        this.active = active;
    }

    public long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public String getDesignation() {
        return designation;
    }

    public Long getBranchId() {
        return branchId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {

        return "\nUser ID: " + userId
                + "\nUsername: " + username
                + "\nFull Name: " + fullName
                + "\nRole: " + role
                + "\nDesignation: " + designation
                + "\nBranch ID: " + branchId
                + "\nCustomer ID: " + customerId
                + "\nStatus: " + (active ? "ACTIVE" : "INACTIVE");
    }
}
