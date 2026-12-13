package com.campus.attendance.dto.auth;

public class LoginResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private long expiresInMs;
    private UserProfileDto user;

    public LoginResponse(String accessToken, long expiresInMs, UserProfileDto user) {
        this.accessToken = accessToken;
        this.expiresInMs = expiresInMs;
        this.user = user;
    }

    public String getAccessToken() { return accessToken; }
    public String getTokenType() { return tokenType; }
    public long getExpiresInMs() { return expiresInMs; }
    public UserProfileDto getUser() { return user; }
}
