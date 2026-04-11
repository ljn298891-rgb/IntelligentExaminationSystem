package com.example.intelligentexaminationsystem.dashboard;

import com.example.intelligentexaminationsystem.dashboard.controller.StudentDashboardController;
import com.example.intelligentexaminationsystem.dashboard.dto.StudentDashboardSummaryResponse;
import com.example.intelligentexaminationsystem.dashboard.service.StudentDashboardService;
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

@WebMvcTest(StudentDashboardController.class)
@Import(StudentDashboardControllerTest.TestSecurityConfig.class)
class StudentDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentDashboardService studentDashboardService;

    @Test
    void shouldReturnStudentDashboardSummary() throws Exception {
        when(studentDashboardService.getSummary(7L)).thenReturn(new StudentDashboardSummaryResponse(
                7L,
                5L,
                new StudentDashboardSummaryResponse.LearnerResultSummary(
                        3,
                        new BigDecimal("78.50"),
                        new BigDecimal("82.00"),
                        new BigDecimal("0.67"),
                        2,
                        LocalDateTime.parse("2026-04-20T10:45:00")
                ),
                new StudentDashboardSummaryResponse.LatestRecommendationSummary(
                        801L,
                        3,
                        LocalDateTime.parse("2026-04-20T11:00:00")
                )
        ));

        mockMvc.perform(get("/api/student/dashboard/7/summary").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.studentId").value(7))
                .andExpect(jsonPath("$.data.availableExamCount").value(5))
                .andExpect(jsonPath("$.data.latestResult.totalExamCount").value(3))
                .andExpect(jsonPath("$.data.latestResult.avgScore").value(78.50))
                .andExpect(jsonPath("$.data.latestResult.latestScore").value(82.00))
                .andExpect(jsonPath("$.data.latestResult.overallMastery").value(0.67))
                .andExpect(jsonPath("$.data.latestResult.weakKnowledgeCount").value(2))
                .andExpect(jsonPath("$.data.latestResult.lastAnalyzedAt").value("2026-04-20T10:45:00"))
                .andExpect(jsonPath("$.data.latestRecommendation.snapshotId").value(801))
                .andExpect(jsonPath("$.data.latestRecommendation.recommendationCount").value(3))
                .andExpect(jsonPath("$.data.latestRecommendation.generatedAt").value("2026-04-20T11:00:00"));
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
