package com.adpulse.common.security;


public record AuthenticatedUser(Long id, String email, String role) {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_ADVERTISER = "ADVERTISER";

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
