package com.portfolio.mentorship_platform.controller;



import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class RoleTestController {

    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public Map<String, String> userAccess() {
        return Map.of(
                "message", "USER access granted"
        );
    }

    @GetMapping("/mentor")
    @PreAuthorize("hasRole('MENTOR')")
    public Map<String, String> mentorAccess() {
        return Map.of(
                "message", "MENTOR access granted"
        );
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> adminAccess() {
        return Map.of(
                "message", "ADMIN access granted"
        );
    }
}