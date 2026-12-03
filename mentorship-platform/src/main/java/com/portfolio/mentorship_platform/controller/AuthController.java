package com.portfolio.mentorship_platform.controller;
//
//
//
//import com.portfolio.mentorship_platform.dto.RegisterRequest;
//import com.portfolio.mentorship_platform.dto.UserResponse;
//import com.portfolio.mentorship_platform.service.UserService;
//
//import jakarta.validation.Valid;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/auth")
//public class AuthController {
//
//    private final UserService userService;
//
//    public AuthController(UserService userService) {
//        this.userService = userService;
//    }
//
//    @PostMapping("/register")
//    @ResponseStatus(HttpStatus.CREATED)
//    public UserResponse register(
//            @Valid @RequestBody RegisterRequest request) {
//
//        return userService.register(request);
//    }
//}


import com.portfolio.mentorship_platform.dto.AuthResponse;
import com.portfolio.mentorship_platform.dto.LoginRequest;
import com.portfolio.mentorship_platform.dto.RegisterRequest;
import com.portfolio.mentorship_platform.dto.UserResponse;

import com.portfolio.mentorship_platform.service.AuthService;
import com.portfolio.mentorship_platform.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(
            UserService userService,
            AuthService authService) {

        this.userService = userService;
        this.authService = authService;
    }
    @GetMapping("/me")
    public java.util.Map<String, Object> getCurrentUser(
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            org.springframework.security.core.userdetails.UserDetails user) {

        return java.util.Map.of(
                "email", user.getUsername(),
                "roles", user.getAuthorities()
                        .stream()
                        .map(authority -> authority.getAuthority())
                        .toList(),
                "message", "Authenticated successfully"
        );
    }
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
            @Valid @RequestBody RegisterRequest request) {

        return userService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}