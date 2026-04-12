package com.example.intelligentexaminationsystem.paper;

import com.example.intelligentexaminationsystem.domain.paper.PaperTemplate;
import com.example.intelligentexaminationsystem.paper.controller.PaperTemplateController;
import com.example.intelligentexaminationsystem.paper.dto.CreatePaperTemplateRequest;
import com.example.intelligentexaminationsystem.paper.service.PaperTemplateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaperTemplateController.class)
@Import(PaperTemplateControllerTest.TestSecurityConfig.class)
class PaperTemplateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaperTemplateService paperTemplateService;

    @Test
    void shouldCreatePaperTemplateSuccessfully() throws Exception {
        PaperTemplate paperTemplate = PaperTemplate.create(
                "Database Final Paper",
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("100.00"),
                120,
                "ACTIVE");
        paperTemplate.setId(88L);

        when(paperTemplateService.create(argThat(request ->
                request.name().equals("Database Final Paper")
                        && request.courseId().equals(7L)
                        && request.targetDifficulty().compareTo(new BigDecimal("0.60")) == 0
                        && request.totalScore().compareTo(new BigDecimal("100.00")) == 0
                        && request.durationMinutes().equals(120)
                        && request.status().equals("ACTIVE")
                        && request.rules().size() == 1
                        && request.rules().get(0).questionType().equals("SINGLE_CHOICE")
                        && request.rules().get(0).questionCount().equals(10)
                        && request.rules().get(0).scorePerQuestion().compareTo(new BigDecimal("2.00")) == 0
                        && request.rules().get(0).requiredKnowledgeIds().equals(java.util.List.of(11L, 12L)))))
                .thenReturn(paperTemplate);

        mockMvc.perform(post("/api/paper-templates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Database Final Paper",
                                  "courseId":7,
                                  "targetDifficulty":0.60,
                                  "totalScore":100.00,
                                  "durationMinutes":120,
                                  "status":"ACTIVE",
                                  "rules":[
                                    {
                                      "questionType":"SINGLE_CHOICE",
                                      "questionCount":10,
                                      "scorePerQuestion":2.00,
                                      "requiredKnowledgeIds":[11,12]
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.id").value(88))
                .andExpect(jsonPath("$.data.name").value("Database Final Paper"))
                .andExpect(jsonPath("$.data.courseId").value(7))
                .andExpect(jsonPath("$.data.targetDifficulty").value(0.60))
                .andExpect(jsonPath("$.data.totalScore").value(100.00))
                .andExpect(jsonPath("$.data.durationMinutes").value(120))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @TestConfiguration
    @EnableWebSecurity
    static class TestSecurityConfig {

        @Bean
        SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
            return http.csrf(AbstractHttpConfigurer::disable)
                    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(registry -> registry.anyRequest().permitAll())
                    .build();
        }

        @Bean
        PasswordEncoder passwordEncoder() {
            return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        }
    }
}
