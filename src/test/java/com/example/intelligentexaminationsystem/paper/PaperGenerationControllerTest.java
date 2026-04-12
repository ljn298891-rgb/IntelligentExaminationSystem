package com.example.intelligentexaminationsystem.paper;

import com.example.intelligentexaminationsystem.paper.controller.PaperGenerationController;
import com.example.intelligentexaminationsystem.paper.dto.GenerationSummaryResponse;
import com.example.intelligentexaminationsystem.paper.dto.GeneratePaperRequest;
import com.example.intelligentexaminationsystem.paper.service.PaperGenerationService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaperGenerationController.class)
@Import(PaperGenerationControllerTest.TestSecurityConfig.class)
class PaperGenerationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaperGenerationService paperGenerationService;

    @Test
    void shouldGeneratePaperFromTemplate() throws Exception {
        when(paperGenerationService.generate(any(GeneratePaperRequest.class)))
                .thenReturn(new GenerationSummaryResponse(
                        1L,
                        101L,
                        new BigDecimal("0.9234"),
                        3,
                        12,
                        "GENERATED"));

        mockMvc.perform(post("/api/papers/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "templateId":101,
                                  "generator":"teacher1",
                                  "populationSize":40,
                                  "maxGenerations":80
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.paperId").value(1))
                .andExpect(jsonPath("$.data.templateId").value(101))
                .andExpect(jsonPath("$.data.fitness").value(0.9234))
                .andExpect(jsonPath("$.data.generationCount").value(3))
                .andExpect(jsonPath("$.data.questionCount").value(12))
                .andExpect(jsonPath("$.data.status").value("GENERATED"));
    }

    @Test
    void shouldRejectNonPositiveGenerationParameters() throws Exception {
        mockMvc.perform(post("/api/papers/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "templateId":101,
                                  "generator":"teacher1",
                                  "populationSize":0,
                                  "maxGenerations":-1
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(paperGenerationService);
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
