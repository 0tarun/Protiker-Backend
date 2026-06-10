package com.pothikar.protikerbackend.dto;

public class AuthResponse {

    private boolean success;
    private Long id;
    private String sessionToken;
    private String name;
    private String email;
    private String role;
    private String message;

    public AuthResponse() {
    }

    // ── Static factory helpers ──

    public static AuthResponse success(Long id, String sessionToken, String name, String email, String role) {
        AuthResponse res = new AuthResponse();
        res.success = true;
        res.id = id;
        res.sessionToken = sessionToken;
        res.name = name;
        res.email = email;
        res.role = role;
        res.message = null;
        return res;
    }

    public static AuthResponse error(String message) {
        AuthResponse res = new AuthResponse();
        res.success = false;
        res.message = message;
        return res;
    }

    // ── Getters & Setters ──

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getSessionToken() {
        return sessionToken;
    }

    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
