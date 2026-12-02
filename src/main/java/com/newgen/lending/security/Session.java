package com.newgen.lending.security;

import java.util.Set;

import com.newgen.lending.model.AppUser;

public class Session {

    private final AppUser user;
    private final Set<String> permissions;

    public Session(AppUser user, Set<String> permissions) {
        this.user = user;
        this.permissions = Set.copyOf(permissions);
    }

    public AppUser getUser() {
        return user;
    }

    public Set<String> getPermissions() {
        return permissions;
    }

    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }

    public boolean isAdmin() {
        return "ADMIN".equals(user.getRole());
    }

    public boolean isEmployee() {
        return "EMPLOYEE".equals(user.getRole());
    }

    public boolean isCustomer() {
        return "CUSTOMER".equals(user.getRole());
    }
}
