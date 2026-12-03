package com.portfolio.mentorship_platform.service;



import com.portfolio.mentorship_platform.dto.RegisterRequest;
import com.portfolio.mentorship_platform.dto.UserResponse;

public interface UserService {

    UserResponse register(RegisterRequest request);
}
