package com.example.intelligentexaminationsystem.dashboard;

import com.example.intelligentexaminationsystem.dashboard.controller.AdminDashboardController;
import com.example.intelligentexaminationsystem.dashboard.dto.AdminDashboardSummaryResponse;
import com.example.intelligentexaminationsystem.dashboard.service.AdminDashboardService;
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
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminDashboardController.class)
@Import(AdminDashboardControllerTest.TestSecurityConfig.class)
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminDashboardService adminDashboardService;

    @Test
    void shouldReturnAdminDashboardSummary() throws Exception {
        when(adminDashboardService.getSummary()).thenReturn(new AdminDashboardSummaryResponse(
                18L,
                4L,
                12L,
                9L,
                6L,
                144L,
                7L,
                new AdminDashboardSummaryResponse.LearnerProfileSummary(
                        7L,
                        3,
                        new BigDecimal("78.50"),
                        new BigDecimal("82.00"),
                        new BigDecimal("0.67"),
                        2,
                        LocalDateTime.parse("2026-04-20T10:45:00")
                )
        ));

        mockMvc.perform(get("/api/admin/dashboard/summary").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.userCount").value(18))
                .andExpect(jsonPath("$.data.teacherCount").value(4))
                .andExpect(jsonPath("$.data.studentCount").value(12))
                .andExpect(jsonPath("$.data.examCount").value(9))
                .andExpect(jsonPath("$.data.generatedPaperCount").value(6))
                .andExpect(jsonPath("$.data.questionCount").value(144))
                .andExpect(jsonPath("$.data.learnerProfileCount").value(7))
                .andExpect(jsonPath("$.data.latestLearnerProfile.studentId").value(7))
                .andExpect(jsonPath("$.data.latestLearnerProfile.totalExamCount").value(3))
                .andExpect(jsonPath("$.data.latestLearnerProfile.avgScore").value(78.50))
                .andExpect(jsonPath("$.data.latestLearnerProfile.latestScore").value(82.00))
                .andExpect(jsonPath("$.data.latestLearnerProfile.overallMastery").value(0.67))
                .andExpect(jsonPath("$.data.latestLearnerProfile.weakKnowledgeCount").value(2))
                .andExpect(jsonPath("$.data.latestLearnerProfile.lastAnalyzedAt").value("2026-04-20T10:45:00"));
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
    }
}
