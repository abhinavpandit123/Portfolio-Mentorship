package com.portfolio.mentorship_platform.service;
import com.portfolio.mentorship_platform.dto.AuthResponse;
import com.portfolio.mentorship_platform.dto.LoginRequest;

public interface AuthService {

    AuthResponse login(LoginRequest request);
}
