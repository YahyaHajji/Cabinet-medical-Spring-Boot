package com.cabinetmedical.controller;

import com.cabinetmedical.dto.JwtRequest;
import com.cabinetmedical.dto.JwtResponse;
import com.cabinetmedical.security.CustomUserDetailsService;
import com.cabinetmedical.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication controller for JWT-based login.
 * Follows Spring Boot 4.1 best practices with constructor injection.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest request) {
        // Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        // Load user details
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
        
        // Extract role from UserDetailsAdapter
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .orElse("");

        // Generate JWT token
        String token = jwtService.generateToken(userDetails, role);

        return ResponseEntity.ok(JwtResponse.of(token, request.username(), role));
    }
}

