package com.example.intelligentexaminationsystem.auth.dto;

public record LoginResponse(
        Long userId,
        String username,
        String role,
        String token
) {
}
