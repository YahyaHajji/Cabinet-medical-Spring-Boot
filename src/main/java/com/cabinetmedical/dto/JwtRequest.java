package com.cabinetmedical.dto;

/**
 * DTO for JWT authentication request.
 * Uses Java 21 Record following Spring Boot 4.1 best practices.
 */
public record JwtRequest(
        String username,
        String password
) {
}

