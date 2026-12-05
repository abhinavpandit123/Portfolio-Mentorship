package com.portfolio.mentorship_platform.security;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SecurityAndJwtFilterTest {

    private static final String TEST_SECRET = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    private Map<String, UserDetails> usersByEmail;
    private JwtService jwtService;
    private JwtAuthenticationFilter filter;
    private SecurityConfig securityConfig;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        usersByEmail = new HashMap<>();
        UserDetailsService stubUserDetailsService = email -> {
            UserDetails found = usersByEmail.get(email);
            if (found == null) {
                throw new UsernameNotFoundException("User not found");
            }
            return found;
        };

        jwtService = new JwtService(TEST_SECRET);
        filter = new JwtAuthenticationFilter(jwtService, stubUserDetailsService);
        securityConfig = new SecurityConfig(filter, null);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validToken_authenticatesEnabledUser() throws Exception {
        UserDetails user = User.withUsername("admin@example.com")
                .password("pw")
                .authorities("ROLE_ADMIN")
                .build();
        usersByEmail.put("admin@example.com", user);
        String token = jwtService.generateToken(user);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/admin/users");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("admin@example.com", SecurityContextHolder.getContext().getAuthentication().getName());
        assertNull(request.getAttribute(JwtAuthenticationFilter.AUTH_ERROR_ATTRIBUTE));
    }

    @Test
    void disabledUser_isNotAuthenticatedAndSetsAuthError() throws Exception {
        UserDetails disabled = User.withUsername("suspended@example.com")
                .password("pw")
                .disabled(true)
                .authorities("ROLE_USER")
                .build();
        usersByEmail.put("suspended@example.com", disabled);
        String token = jwtService.generateToken(disabled);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("User account is disabled or suspended",
                request.getAttribute(JwtAuthenticationFilter.AUTH_ERROR_ATTRIBUTE));
    }

    @Test
    void invalidToken_setsAuthErrorAndClearsContext() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles/me");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer not.a.valid.jwt");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("Invalid JWT token",
                request.getAttribute(JwtAuthenticationFilter.AUTH_ERROR_ATTRIBUTE));
    }

    @Test
    void authenticationEntryPoint_returns401InsteadOf403() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles/me");
        request.setAttribute(JwtAuthenticationFilter.AUTH_ERROR_ATTRIBUTE, "JWT token has expired. Please log in again.");
        MockHttpServletResponse response = new MockHttpServletResponse();

        securityConfig.restAuthenticationEntryPoint()
                .commence(request, response, new InsufficientAuthenticationException("Full authentication required"));

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        assertTrue(response.getContentAsString().contains("JWT token has expired"));
    }

    @Test
    void accessDeniedHandler_returns403Json() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/admin/users");
        MockHttpServletResponse response = new MockHttpServletResponse();

        securityConfig.restAccessDeniedHandler()
                .handle(request, response, new AccessDeniedException("Denied"));

        assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
        assertTrue(response.getContentAsString().contains("Access denied"));
    }
}
