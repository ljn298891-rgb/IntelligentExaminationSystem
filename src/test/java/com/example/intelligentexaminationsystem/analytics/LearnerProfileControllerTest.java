package com.example.intelligentexaminationsystem.analytics;

import com.example.intelligentexaminationsystem.analytics.controller.LearnerProfileController;
import com.example.intelligentexaminationsystem.analytics.dto.LatestLearnerRecommendationsResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerAnalysisSnapshotResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerKnowledgeMasteryItemResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerProfileResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerRecommendationItemResponse;
import com.example.intelligentexaminationsystem.analytics.service.LearnerProfileQueryService;
import com.example.intelligentexaminationsystem.analytics.service.LearnerRecommendationQueryService;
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
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LearnerProfileController.class)
@Import(LearnerProfileControllerTest.TestSecurityConfig.class)
class LearnerProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LearnerProfileQueryService learnerProfileQueryService;

    @MockitoBean
    private LearnerRecommendationQueryService learnerRecommendationQueryService;

    @Test
    void shouldGetLatestLearnerProfile() throws Exception {
        when(learnerProfileQueryService.getProfile(7L)).thenReturn(new LearnerProfileResponse(
                7L,
                2,
                new BigDecimal("7.00"),
                new BigDecimal("8.00"),
                new BigDecimal("0.50"),
                1,
                LocalDateTime.parse("2026-04-20T10:45:00")
        ));

        mockMvc.perform(get("/api/learner-profiles/7").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.studentId").value(7))
                .andExpect(jsonPath("$.data.totalExamCount").value(2))
                .andExpect(jsonPath("$.data.avgScore").value(7.00))
                .andExpect(jsonPath("$.data.latestScore").value(8.00))
                .andExpect(jsonPath("$.data.overallMastery").value(0.50))
                .andExpect(jsonPath("$.data.weakKnowledgeCount").value(1))
                .andExpect(jsonPath("$.data.lastAnalyzedAt").value("2026-04-20T10:45:00"));
    }

    @Test
    void shouldGetKnowledgeMasteryList() throws Exception {
        when(learnerProfileQueryService.getMastery(7L)).thenReturn(List.of(
                new LearnerKnowledgeMasteryItemResponse(
                        101L,
                        "Database Transactions",
                        2,
                        new BigDecimal("0.50"),
                        true,
                        LocalDateTime.parse("2026-04-20T10:45:00")
                )
        ));

        mockMvc.perform(get("/api/learner-profiles/7/mastery").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].knowledgeId").value(101))
                .andExpect(jsonPath("$.data[0].knowledgeName").value("Database Transactions"))
                .andExpect(jsonPath("$.data[0].attemptCount").value(2))
                .andExpect(jsonPath("$.data[0].masteryScore").value(0.50))
                .andExpect(jsonPath("$.data[0].weak").value(true));
    }

    @Test
    void shouldGetLatestRecommendations() throws Exception {
        when(learnerRecommendationQueryService.getLatestRecommendations(7L)).thenReturn(
                new LatestLearnerRecommendationsResponse(
                        801L,
                        List.of(
                                new LearnerRecommendationItemResponse(
                                        101L,
                                        "PRACTICE",
                                        "ACTIVE",
                                        "This knowledge point shows low recent mastery. The recommended questions focus on reinforcing the weak area with gradually appropriate difficulty.",
                                        "adaptive-difficulty",
                                        "v1",
                                        "0_40_TO_0_59",
                                        "MEDIUM_THEN_LOW",
                                        List.of(9101L, 9102L)
                                )
                        )
                )
        );

        mockMvc.perform(get("/api/learner-profiles/7/recommendations/latest").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.snapshotId").value(801))
                .andExpect(jsonPath("$.data.recommendations[0].knowledgeId").value(101))
                .andExpect(jsonPath("$.data.recommendations[0].recommendationType").value("PRACTICE"))
                .andExpect(jsonPath("$.data.recommendations[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.recommendations[0].strategyCode").value("adaptive-difficulty"))
                .andExpect(jsonPath("$.data.recommendations[0].questionIds[0]").value(9101))
                .andExpect(jsonPath("$.data.recommendations[0].questionIds[1]").value(9102));
    }

    @Test
    void shouldGetAnalysisSnapshots() throws Exception {
        when(learnerProfileQueryService.getAnalysisSnapshots(7L)).thenReturn(List.of(
                new LearnerAnalysisSnapshotResponse(
                        801L,
                        new BigDecimal("8.00"),
                        new BigDecimal("0.50"),
                        1,
                        LocalDateTime.parse("2026-04-20T10:45:00")
                )
        ));

        mockMvc.perform(get("/api/learner-profiles/7/analysis-snapshots").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].snapshotId").value(801))
                .andExpect(jsonPath("$.data[0].totalScore").value(8.00))
                .andExpect(jsonPath("$.data[0].overallMastery").value(0.50))
                .andExpect(jsonPath("$.data[0].weakKnowledgeCount").value(1));
    }

    @Test
    void shouldReturnNotFoundWhenLearnerProfileDoesNotExist() throws Exception {
        when(learnerProfileQueryService.getProfile(99L)).thenThrow(new NoSuchElementException("Learner profile not found: 99"));

        mockMvc.perform(get("/api/learner-profiles/99").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Learner profile not found: 99"));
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
