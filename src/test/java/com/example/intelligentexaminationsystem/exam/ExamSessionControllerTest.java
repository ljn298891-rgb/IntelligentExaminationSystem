package com.example.intelligentexaminationsystem.exam;

import com.example.intelligentexaminationsystem.exam.controller.ExamSessionController;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionDetailResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionQuestionResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSubmissionResponse;
import com.example.intelligentexaminationsystem.exam.dto.SaveAnswerRequest;
import com.example.intelligentexaminationsystem.exam.dto.SubmitExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.StartExamRequest;
import com.example.intelligentexaminationsystem.exam.service.ExamSessionService;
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
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExamSessionController.class)
@Import(ExamSessionControllerTest.TestSecurityConfig.class)
class ExamSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExamSessionService examSessionService;

    @Test
    void shouldStartExamSessionSuccessfully() throws Exception {
        when(examSessionService.start(any(StartExamRequest.class)))
                .thenReturn(new ExamSessionResponse(
                        301L,
                        88L,
                        7L,
                        "IN_PROGRESS",
                        LocalDateTime.parse("2026-04-20T09:00:00"),
                        null,
                        7200
                ));

        mockMvc.perform(post("/api/exam-sessions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "examId":88,
                                  "studentId":7
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.sessionId").value(301))
                .andExpect(jsonPath("$.data.examId").value(88))
                .andExpect(jsonPath("$.data.studentId").value(7))
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.startedAt").value("2026-04-20T09:00:00"))
                .andExpect(jsonPath("$.data.submittedAt").doesNotExist())
                .andExpect(jsonPath("$.data.remainingSeconds").value(7200));
    }

    @Test
    void shouldRejectMissingStartFields() throws Exception {
        mockMvc.perform(post("/api/exam-sessions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "examId":88
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(examSessionService);
    }

    @Test
    void shouldReturnNotFoundWhenExamIsMissing() throws Exception {
        doThrow(new NoSuchElementException("Exam not found: 88"))
                .when(examSessionService).start(any(StartExamRequest.class));

        mockMvc.perform(post("/api/exam-sessions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "examId":88,
                                  "studentId":7
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Exam not found: 88"));
    }

    @Test
    void shouldSaveAnswerSuccessfully() throws Exception {
        mockMvc.perform(post("/api/exam-sessions/301/answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "questionId":9001,
                                  "answerContent":"B"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.sessionId").value(301))
                .andExpect(jsonPath("$.data.questionId").value(9001));
    }

    @Test
    void shouldRejectMissingSaveAnswerFields() throws Exception {
        mockMvc.perform(post("/api/exam-sessions/301/answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "questionId":9001
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(examSessionService);
    }

    @Test
    void shouldReturnNotFoundWhenSessionIsMissingForAnswerSave() throws Exception {
        doThrow(new NoSuchElementException("Exam session not found: 301"))
                .when(examSessionService).saveAnswer(eq(301L), any(SaveAnswerRequest.class));

        mockMvc.perform(post("/api/exam-sessions/301/answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "questionId":9001,
                                  "answerContent":"B"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Exam session not found: 301"));
    }

    @Test
    void shouldReturnConflictWhenSessionIsInactiveForAnswerSave() throws Exception {
        doThrow(new IllegalStateException("Exam session is not active: 301"))
                .when(examSessionService).saveAnswer(eq(301L), any(SaveAnswerRequest.class));

        mockMvc.perform(post("/api/exam-sessions/301/answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "questionId":9001,
                                  "answerContent":"B"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Exam session is not active: 301"));
    }

    @Test
    void shouldReturnSessionDetailForExamPage() throws Exception {
        when(examSessionService.getDetail(301L)).thenReturn(new ExamSessionDetailResponse(
                301L,
                88L,
                7L,
                "Database Final Exam",
                201L,
                120,
                2,
                LocalDateTime.parse("2026-04-20T09:15:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "IN_PROGRESS",
                false,
                5400,
                List.of(new ExamSessionQuestionResponse(
                        9001L,
                        1,
                        BigDecimal.valueOf(5),
                        "SINGLE_CHOICE",
                        "What is 2 + 2?",
                        "EASY",
                        "B",
                        LocalDateTime.parse("2026-04-20T09:20:00"),
                        List.of(
                                new ExamSessionQuestionResponse.OptionResponse("A", "3"),
                                new ExamSessionQuestionResponse.OptionResponse("B", "4")
                        )
                ))
        ));

        mockMvc.perform(get("/api/exam-sessions/301").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.sessionId").value(301))
                .andExpect(jsonPath("$.data.examId").value(88))
                .andExpect(jsonPath("$.data.studentId").value(7))
                .andExpect(jsonPath("$.data.examTitle").value("Database Final Exam"))
                .andExpect(jsonPath("$.data.generatedPaperId").value(201))
                .andExpect(jsonPath("$.data.durationMinutes").value(120))
                .andExpect(jsonPath("$.data.questionCount").value(2))
                .andExpect(jsonPath("$.data.startedAt").value("2026-04-20T09:15:00"))
                .andExpect(jsonPath("$.data.expectedEndAt").value("2026-04-20T11:00:00"))
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.submitLocked").value(false))
                .andExpect(jsonPath("$.data.remainingSeconds").value(5400))
                .andExpect(jsonPath("$.data.questions[0].questionId").value(9001))
                .andExpect(jsonPath("$.data.questions[0].savedAnswer").value("B"))
                .andExpect(jsonPath("$.data.questions[0].options[1].optionContent").value("4"));
    }

    @Test
    void shouldReturnNotFoundWhenSessionDetailIsMissing() throws Exception {
        doThrow(new NoSuchElementException("Exam session not found: 301"))
                .when(examSessionService).getDetail(301L);

        mockMvc.perform(get("/api/exam-sessions/301").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Exam session not found: 301"));
    }

    @Test
    void shouldSubmitExamSessionSuccessfully() throws Exception {
        when(examSessionService.submit(eq(301L), any(SubmitExamRequest.class)))
                .thenReturn(new ExamSubmissionResponse(
                        301L,
                        88L,
                        7L,
                        "SUBMITTED",
                        java.math.BigDecimal.valueOf(12.5),
                        java.math.BigDecimal.valueOf(12.5),
                        java.math.BigDecimal.ZERO,
                        LocalDateTime.parse("2026-04-20T11:00:00"),
                        801L
                ));

        mockMvc.perform(post("/api/exam-sessions/301/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OK"))
                .andExpect(jsonPath("$.data.sessionId").value(301))
                .andExpect(jsonPath("$.data.examId").value(88))
                .andExpect(jsonPath("$.data.studentId").value(7))
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.data.totalScore").value(12.5))
                .andExpect(jsonPath("$.data.objectiveScore").value(12.5))
                .andExpect(jsonPath("$.data.subjectiveScore").value(0.0))
                .andExpect(jsonPath("$.data.submittedAt").value("2026-04-20T11:00:00"))
                .andExpect(jsonPath("$.data.analysisSnapshotId").value(801));
    }

    @Test
    void shouldReturnNotFoundWhenSessionIsMissingForSubmit() throws Exception {
        doThrow(new NoSuchElementException("Exam session not found: 301"))
                .when(examSessionService).submit(eq(301L), any(SubmitExamRequest.class));

        mockMvc.perform(post("/api/exam-sessions/301/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Exam session not found: 301"));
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
