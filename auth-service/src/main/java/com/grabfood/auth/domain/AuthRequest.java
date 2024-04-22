package com.grabfood.auth.domain;

public class AuthRequest {
    private String username;
    private String password;
    private String email;
    private User.Role role;

    public AuthRequest() {}

    public String getUsername() { return username; }
