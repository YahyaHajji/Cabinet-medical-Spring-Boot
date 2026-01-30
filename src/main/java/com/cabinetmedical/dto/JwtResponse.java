package com.cabinetmedical.dto;

/**
 * DTO for JWT authentication response.
 * Uses Java 21 Record following Spring Boot 4.1 best practices.
 */
public record JwtResponse(
        String token,
        String type,
        String username,
        String role
) {
    public static JwtResponse of(String token, String username, String role) {
        return new JwtResponse(token, "Bearer", username, role);
    }
}

