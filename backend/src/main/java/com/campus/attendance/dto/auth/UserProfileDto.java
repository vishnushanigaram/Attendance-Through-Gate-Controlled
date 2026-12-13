package com.campus.attendance.dto.auth;

import com.campus.attendance.enums.Role;

public class UserProfileDto {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Role role;
    private String code;
    private Long profileId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }
}
