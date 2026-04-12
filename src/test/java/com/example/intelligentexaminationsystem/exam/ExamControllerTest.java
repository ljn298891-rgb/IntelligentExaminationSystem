package com.example.intelligentexaminationsystem.exam;

import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.exam.controller.ExamController;
import com.example.intelligentexaminationsystem.exam.dto.CreateExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.ExamDetailResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamListItemResponse;
import com.example.intelligentexaminationsystem.exam.service.ExamService;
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

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

@WebMvcTest(ExamController.class)
@Import(ExamControllerTest.TestSecurityConfig.class)
class ExamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExamService examService;

    @Test
    void shouldPublishExamSuccessfully() throws Exception {
        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO");
        exam.setId(88L);

        when(examService.create(any(CreateExamRequest.class))).thenReturn(exam);

        mockMvc.perform(post("/api/exams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "generatedPaperId":201,
                                  "name":"Database Final Exam",
                                  "status":"PUBLISHED",
                                  "startTime":"2026-04-20T09:00:00",
                                  "endTime":"2026-04-20T11:00:00",
                                  "scoringStrategy":"AUTO"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.id").value(88))
                .andExpect(jsonPath("$.data.generatedPaperId").value(201))
                .andExpect(jsonPath("$.data.name").value("Database Final Exam"))
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.data.startTime").value("2026-04-20T09:00:00"))
                .andExpect(jsonPath("$.data.endTime").value("2026-04-20T11:00:00"))
                .andExpect(jsonPath("$.data.scoringStrategy").value("AUTO"));
    }

    @Test
    void shouldRejectMissingPublishFields() throws Exception {
        mockMvc.perform(post("/api/exams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "generatedPaperId":201,
                                  "status":"PUBLISHED",
                                  "startTime":"2026-04-20T09:00:00",
                                  "endTime":"2026-04-20T11:00:00",
                                  "scoringStrategy":"AUTO"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(examService);
    }

    @Test
    void shouldReturnNotFoundWhenGeneratedPaperIsMissing() throws Exception {
        doThrow(new java.util.NoSuchElementException("Generated paper not found: 201"))
                .when(examService).create(any(CreateExamRequest.class));

        mockMvc.perform(post("/api/exams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "generatedPaperId":201,
                                  "name":"Database Final Exam",
                                  "status":"PUBLISHED",
                                  "startTime":"2026-04-20T09:00:00",
                                  "endTime":"2026-04-20T11:00:00",
                                  "scoringStrategy":"AUTO"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Generated paper not found: 201"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void shouldReturnExamDetailForStudentStartPage() throws Exception {
        when(examService.getDetail(88L)).thenReturn(new ExamDetailResponse("Database Final Exam", 120, 201L, 12));

        mockMvc.perform(get("/api/exams/88").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.title").value("Database Final Exam"))
                .andExpect(jsonPath("$.data.durationMinutes").value(120))
                .andExpect(jsonPath("$.data.generatedPaperId").value(201))
                .andExpect(jsonPath("$.data.questionCount").value(12));
    }

    @Test
    void shouldReturnPublishedExamListForStudentExamEntry() throws Exception {
        when(examService.listPublished()).thenReturn(List.of(
                new ExamListItemResponse(
                        88L,
                        "Database Final Exam",
                        "PUBLISHED",
                        LocalDateTime.parse("2026-04-20T09:00:00"),
                        LocalDateTime.parse("2026-04-20T11:00:00"),
                        120,
                        12
                )
        ));

        mockMvc.perform(get("/api/exams?status=PUBLISHED").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].examId").value(88))
                .andExpect(jsonPath("$.data[0].title").value("Database Final Exam"))
                .andExpect(jsonPath("$.data[0].durationMinutes").value(120))
                .andExpect(jsonPath("$.data[0].questionCount").value(12));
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
