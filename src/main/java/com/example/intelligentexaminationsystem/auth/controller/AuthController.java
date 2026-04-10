package com.example.intelligentexaminationsystem.auth.controller;

import com.example.intelligentexaminationsystem.auth.dto.LoginRequest;
import com.example.intelligentexaminationsystem.auth.dto.LoginResponse;
import com.example.intelligentexaminationsystem.auth.service.AuthService;
import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }
}
