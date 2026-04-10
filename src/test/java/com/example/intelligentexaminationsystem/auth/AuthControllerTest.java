package com.example.intelligentexaminationsystem.auth;

import com.example.intelligentexaminationsystem.auth.controller.AuthController;
import com.example.intelligentexaminationsystem.auth.service.AuthService;
import com.example.intelligentexaminationsystem.auth.dto.LoginResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {

    private final AuthService authService = mock(AuthService.class);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService))
            .build();

    @Test
    void shouldReturnTokenForValidLogin() throws Exception {
        when(authService.login(any()))
                .thenReturn(new LoginResponse(1L, "teacher1", "teacher", "token-value"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"teacher1","password":"123456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").exists());
    }
}
