package com.portfolio.mentorship_platform.service.impl;
import com.portfolio.mentorship_platform.dto.AuthResponse;
import com.portfolio.mentorship_platform.dto.LoginRequest;
import com.portfolio.mentorship_platform.dto.UserResponse;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.security.JwtService;
import com.portfolio.mentorship_platform.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    request.getPassword()
                            )
                    );

            UserDetails userDetails =
                    (UserDetails) authentication.getPrincipal();

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.UNAUTHORIZED,
                                    "Invalid email or password"
                            )
                    );

            String token = jwtService.generateToken(userDetails);

            return new AuthResponse(
                    token,
                    "Bearer",
                    jwtService.getExpirationSeconds(),
                    UserResponse.from(user)
            );

        } catch (org.springframework.security.core.AuthenticationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }
    }
}