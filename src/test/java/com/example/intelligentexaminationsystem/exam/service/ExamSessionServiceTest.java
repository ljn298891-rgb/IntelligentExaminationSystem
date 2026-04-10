package com.example.intelligentexaminationsystem.exam.service;

import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.domain.exam.ExamAnswer;
import com.example.intelligentexaminationsystem.domain.exam.ExamSession;
import com.example.intelligentexaminationsystem.analytics.service.LearnerAnalyticsService;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionResponse;
import com.example.intelligentexaminationsystem.exam.dto.SaveAnswerRequest;
import com.example.intelligentexaminationsystem.exam.dto.ExamSubmissionResponse;
import com.example.intelligentexaminationsystem.exam.dto.SubmitExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.StartExamRequest;
import com.example.intelligentexaminationsystem.repository.exam.ExamAnswerRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamSessionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExamSessionServiceTest {

    private final ExamRepository examRepository = mock(ExamRepository.class);
    private final ExamSessionRepository examSessionRepository = mock(ExamSessionRepository.class);
    private final ExamAnswerRepository examAnswerRepository = mock(ExamAnswerRepository.class);
    private final ExamRuntimeStateService examRuntimeStateService = mock(ExamRuntimeStateService.class);
    private final ExamScoringService examScoringService = mock(ExamScoringService.class);
    private final LearnerAnalyticsService learnerAnalyticsService = mock(LearnerAnalyticsService.class);
    private final ExamSessionService examSessionService =
            new ExamSessionService(
                    examRepository,
                    examSessionRepository,
                    examAnswerRepository,
                    examRuntimeStateService,
                    examScoringService,
                    learnerAnalyticsService
            );

    @Test
    void shouldCreateExamSessionAndPersistRuntimeState() {
        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO"
        );
        exam.setId(88L);

        when(examRepository.findById(88L)).thenReturn(Optional.of(exam));
        when(examSessionRepository.findByExamIdAndStudentId(88L, 7L)).thenReturn(Optional.empty());
        when(examSessionRepository.save(any(ExamSession.class))).thenAnswer(invocation -> {
            ExamSession session = invocation.getArgument(0);
            session.setId(301L);
            return session;
        });

        ExamSessionResponse response = examSessionService.start(new StartExamRequest(88L, 7L));

        assertThat(response.sessionId()).isEqualTo(301L);
        assertThat(response.examId()).isEqualTo(88L);
        assertThat(response.studentId()).isEqualTo(7L);
        assertThat(response.status()).isEqualTo("IN_PROGRESS");
        assertThat(response.startedAt()).isNotNull();
        assertThat(response.submittedAt()).isNull();
        assertThat(response.remainingSeconds()).isEqualTo(expectedRemainingSeconds(response.startedAt(), exam.getEndTime()));

        ArgumentCaptor<ExamSession> sessionCaptor = ArgumentCaptor.forClass(ExamSession.class);
        verify(examSessionRepository).save(sessionCaptor.capture());
        assertThat(sessionCaptor.getValue().getExamId()).isEqualTo(88L);
        assertThat(sessionCaptor.getValue().getStudentId()).isEqualTo(7L);
        assertThat(sessionCaptor.getValue().getStatus()).isEqualTo("IN_PROGRESS");

        verify(examRuntimeStateService).saveSessionState(
                response.sessionId(),
                "IN_PROGRESS",
                response.startedAt(),
                exam.getEndTime(),
                false
        );
    }

    @Test
    void shouldReuseExistingActiveSession() {
        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO"
        );
        exam.setId(88L);

        ExamSession existingSession = ExamSession.create(
                88L,
                7L,
                "IN_PROGRESS",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                null,
                5400
        );
        existingSession.setId(302L);

        when(examRepository.findById(88L)).thenReturn(Optional.of(exam));
        when(examSessionRepository.findByExamIdAndStudentId(88L, 7L)).thenReturn(Optional.of(existingSession));

        ExamSessionResponse response = examSessionService.start(new StartExamRequest(88L, 7L));

        assertThat(response.sessionId()).isEqualTo(302L);
        assertThat(response.remainingSeconds()).isEqualTo(5400);
        verify(examSessionRepository, never()).save(any(ExamSession.class));
        verify(examRuntimeStateService).saveSessionState(
                302L,
                "IN_PROGRESS",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                exam.getEndTime(),
                false
        );
    }

    @Test
    void shouldRejectMissingExamWhenStartingSession() {
        when(examRepository.findById(88L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> examSessionService.start(new StartExamRequest(88L, 7L)))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessage("Exam not found: 88");
    }

    @Test
    void shouldSaveNewAnswerForActiveSession() {
        ExamSession session = ExamSession.create(
                88L,
                7L,
                "IN_PROGRESS",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                null,
                5400
        );
        session.setId(301L);

        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));
        when(examAnswerRepository.findBySessionIdAndQuestionId(301L, 9001L)).thenReturn(Optional.empty());
        when(examAnswerRepository.save(any(ExamAnswer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        examSessionService.saveAnswer(301L, new SaveAnswerRequest(9001L, "B"));

        ArgumentCaptor<ExamAnswer> answerCaptor = ArgumentCaptor.forClass(ExamAnswer.class);
        verify(examAnswerRepository).save(answerCaptor.capture());
        assertThat(answerCaptor.getValue().getId()).isNull();
        assertThat(answerCaptor.getValue().getSessionId()).isEqualTo(301L);
        assertThat(answerCaptor.getValue().getQuestionId()).isEqualTo(9001L);
        assertThat(answerCaptor.getValue().getAnswerContent()).isEqualTo("B");
        assertThat(answerCaptor.getValue().getCorrect()).isNull();
        assertThat(answerCaptor.getValue().getAnsweredAt()).isNotNull();
    }

    @Test
    void shouldUpdateExistingAnswerInsteadOfDuplicatingIt() {
        ExamSession session = ExamSession.create(
                88L,
                7L,
                "IN_PROGRESS",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                null,
                5400
        );
        session.setId(301L);

        ExamAnswer existingAnswer = ExamAnswer.create(
                301L,
                9001L,
                "A",
                null,
                LocalDateTime.parse("2026-04-20T09:20:00")
        );
        existingAnswer.setId(701L);

        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));
        when(examAnswerRepository.findBySessionIdAndQuestionId(301L, 9001L)).thenReturn(Optional.of(existingAnswer));

        examSessionService.saveAnswer(301L, new SaveAnswerRequest(9001L, "D"));

        ArgumentCaptor<ExamAnswer> answerCaptor = ArgumentCaptor.forClass(ExamAnswer.class);
        verify(examAnswerRepository).save(answerCaptor.capture());
        assertThat(answerCaptor.getValue().getId()).isEqualTo(701L);
        assertThat(answerCaptor.getValue().getSessionId()).isEqualTo(301L);
        assertThat(answerCaptor.getValue().getQuestionId()).isEqualTo(9001L);
        assertThat(answerCaptor.getValue().getAnswerContent()).isEqualTo("D");
        assertThat(answerCaptor.getValue().getAnsweredAt()).isNotNull();
    }

    @Test
    void shouldRejectMissingSessionWhenSavingAnswer() {
        when(examSessionRepository.findById(301L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> examSessionService.saveAnswer(301L, new SaveAnswerRequest(9001L, "B")))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessage("Exam session not found: 301");

        verify(examAnswerRepository, never()).save(any(ExamAnswer.class));
    }

    @Test
    void shouldRejectSubmittedSessionWhenSavingAnswer() {
        ExamSession session = ExamSession.create(
                88L,
                7L,
                "SUBMITTED",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                LocalDateTime.parse("2026-04-20T10:45:00"),
                5400
        );
        session.setId(301L);

        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> examSessionService.saveAnswer(301L, new SaveAnswerRequest(9001L, "B")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Exam session is not active: 301");
    }

    @Test
    void shouldRejectInactiveSessionWhenSavingAnswer() {
        ExamSession session = ExamSession.create(
                88L,
                7L,
                "PAUSED",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                null,
                5400
        );
        session.setId(301L);

        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> examSessionService.saveAnswer(301L, new SaveAnswerRequest(9001L, "B")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Exam session is not active: 301");
    }

    @Test
    void shouldSubmitActiveSessionAndLockRuntimeState() {
        ExamSession session = ExamSession.create(
                88L,
                7L,
                "IN_PROGRESS",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                null,
                5400
        );
        session.setId(301L);

        ExamSubmissionResponse submissionResponse = new ExamSubmissionResponse(
                301L,
                88L,
                7L,
                "SUBMITTED",
                java.math.BigDecimal.valueOf(12.5),
                java.math.BigDecimal.valueOf(12.5),
                java.math.BigDecimal.ZERO,
                LocalDateTime.parse("2026-04-20T10:45:00"),
                801L
        );

        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));
        when(examScoringService.scoreAndPersist(session)).thenReturn(submissionResponse);
        when(learnerAnalyticsService.analyzeAfterSubmission(301L)).thenReturn(801L);

        ExamSubmissionResponse response = examSessionService.submit(301L, new SubmitExamRequest());

        assertThat(response).isEqualTo(submissionResponse);
        assertThat(response.analysisSnapshotId()).isEqualTo(801L);

        ArgumentCaptor<ExamSession> sessionCaptor = ArgumentCaptor.forClass(ExamSession.class);
        verify(examSessionRepository).save(sessionCaptor.capture());
        assertThat(sessionCaptor.getValue().getStatus()).isEqualTo("SUBMITTED");
        assertThat(sessionCaptor.getValue().getSubmittedAt()).isNotNull();

        verify(examRuntimeStateService).saveSessionState(
                301L,
                "SUBMITTED",
                session.getStartedAt(),
                session.getSubmittedAt(),
                true
        );
        verify(examScoringService).scoreAndPersist(session);
        verify(learnerAnalyticsService).analyzeAfterSubmission(301L);
    }

    @Test
    void shouldRejectInactiveSessionWhenSubmitting() {
        ExamSession session = ExamSession.create(
                88L,
                7L,
                "PAUSED",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                null,
                5400
        );
        session.setId(301L);

        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> examSessionService.submit(301L, new SubmitExamRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Exam session is not active: 301");

        verify(examScoringService, never()).scoreAndPersist(any(ExamSession.class));
        verify(learnerAnalyticsService, never()).analyzeAfterSubmission(any(Long.class));
    }

    private Integer expectedRemainingSeconds(LocalDateTime startedAt, LocalDateTime expectedEndAt) {
        long seconds = Duration.between(startedAt, expectedEndAt).toSeconds();
        return (int) Math.max(seconds, 0L);
    }
}
