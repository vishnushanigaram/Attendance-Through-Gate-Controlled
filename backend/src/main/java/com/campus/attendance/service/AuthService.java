package com.campus.attendance.service;

import com.campus.attendance.dto.auth.LoginRequest;
import com.campus.attendance.dto.auth.LoginResponse;
import com.campus.attendance.dto.auth.RegisterRequest;
import com.campus.attendance.dto.auth.UserProfileDto;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    UserProfileDto register(RegisterRequest request);
    UserProfileDto getCurrentUserProfile(String username);
}
