package com.example.intelligentexaminationsystem.auth.service;

import com.example.intelligentexaminationsystem.auth.dto.LoginRequest;
import com.example.intelligentexaminationsystem.auth.dto.LoginResponse;
import com.example.intelligentexaminationsystem.common.security.JwtTokenService;
import com.example.intelligentexaminationsystem.domain.user.User;
import com.example.intelligentexaminationsystem.repository.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private static final String ACTIVE_STATUS = "ACTIVE";

    private final UserRepository userRepository;
    private final JwtTokenService jwtTokenService;

    public AuthService(UserRepository userRepository, JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.jwtTokenService = jwtTokenService;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .filter(foundUser -> ACTIVE_STATUS.equalsIgnoreCase(foundUser.getStatus()))
                .filter(foundUser -> request.password().equals(foundUser.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

        String token = jwtTokenService.issueToken(user.getId(), user.getUsername(), user.getRoleType());
        return new LoginResponse(user.getId(), user.getUsername(), user.getRoleType(), token);
    }
}
