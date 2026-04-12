package com.example.intelligentexaminationsystem.exam.service;

import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.domain.exam.ExamAnswer;
import com.example.intelligentexaminationsystem.domain.exam.ExamSession;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaper;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaperQuestion;
import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionOption;
import com.example.intelligentexaminationsystem.analytics.service.LearnerAnalyticsService;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionDetailResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionQuestionResponse;
import com.example.intelligentexaminationsystem.exam.dto.SaveAnswerRequest;
import com.example.intelligentexaminationsystem.exam.dto.ExamSubmissionResponse;
import com.example.intelligentexaminationsystem.exam.dto.SubmitExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.StartExamRequest;
import com.example.intelligentexaminationsystem.repository.exam.ExamAnswerRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamSessionRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperQuestionRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionOptionRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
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
    private final GeneratedPaperRepository generatedPaperRepository = mock(GeneratedPaperRepository.class);
    private final GeneratedPaperQuestionRepository generatedPaperQuestionRepository = mock(GeneratedPaperQuestionRepository.class);
    private final QuestionRepository questionRepository = mock(QuestionRepository.class);
    private final QuestionOptionRepository questionOptionRepository = mock(QuestionOptionRepository.class);
    private final ExamRuntimeStateService examRuntimeStateService = mock(ExamRuntimeStateService.class);
    private final ExamScoringService examScoringService = mock(ExamScoringService.class);
    private final LearnerAnalyticsService learnerAnalyticsService = mock(LearnerAnalyticsService.class);
    private final ExamSessionService examSessionService =
            new ExamSessionService(
                    examRepository,
                    examSessionRepository,
                    examAnswerRepository,
                    generatedPaperRepository,
                    generatedPaperQuestionRepository,
                    questionRepository,
                    questionOptionRepository,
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

    @Test
    void shouldReturnSessionDetailForFrontEnd() {
        LocalDateTime examStartTime = LocalDateTime.now().minusMinutes(15);
        LocalDateTime examEndTime = LocalDateTime.now().plusMinutes(90);
        LocalDateTime startedAt = LocalDateTime.now().minusMinutes(5);
        LocalDateTime answeredAt = LocalDateTime.now().minusMinutes(1);

        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                examStartTime,
                examEndTime,
                "AUTO"
        );
        exam.setId(88L);

        GeneratedPaper generatedPaper = GeneratedPaper.create(
                7L,
                "teacher1",
                new BigDecimal("100.00"),
                new BigDecimal("0.9234"),
                3,
                2,
                120,
                "GENERATED"
        );
        generatedPaper.setId(201L);

        ExamSession session = ExamSession.create(
                88L,
                7L,
                "IN_PROGRESS",
                startedAt,
                null,
                5400
        );
        session.setId(301L);

        GeneratedPaperQuestion firstPaperQuestion = GeneratedPaperQuestion.create(201L, 9001L, 1, new BigDecimal("5.00"));
        GeneratedPaperQuestion secondPaperQuestion = GeneratedPaperQuestion.create(201L, 9002L, 2, new BigDecimal("7.00"));

        Question firstQuestion = Question.create(1L, "SINGLE_CHOICE", "What is 2 + 2?", "EASY", "PUBLISHED", new BigDecimal("5.00"), new BigDecimal("0.10"));
        firstQuestion.setId(9001L);
        Question secondQuestion = Question.create(1L, "SINGLE_CHOICE", "Which keyword creates a class?", "MEDIUM", "PUBLISHED", new BigDecimal("7.00"), new BigDecimal("0.20"));
        secondQuestion.setId(9002L);

        QuestionOption firstOptionA = questionOption(9001L, "A", "3");
        QuestionOption firstOptionB = questionOption(9001L, "B", "4");
        QuestionOption secondOptionA = questionOption(9002L, "A", "class");
        QuestionOption secondOptionB = questionOption(9002L, "B", "def");

        ExamAnswer savedAnswer = ExamAnswer.create(
                301L,
                9001L,
                "B",
                null,
                answeredAt
        );

        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));
        when(examRepository.findById(88L)).thenReturn(Optional.of(exam));
        when(generatedPaperRepository.findById(201L)).thenReturn(Optional.of(generatedPaper));
        when(generatedPaperQuestionRepository.findByGeneratedPaperIdOrderByDisplayOrderAsc(201L))
                .thenReturn(List.of(firstPaperQuestion, secondPaperQuestion));
        when(questionRepository.findAllById(List.of(9001L, 9002L))).thenReturn(List.of(firstQuestion, secondQuestion));
        when(questionOptionRepository.findByQuestionIdInOrderByQuestionIdAscOptionLabelAsc(List.of(9001L, 9002L)))
                .thenReturn(List.of(firstOptionA, firstOptionB, secondOptionA, secondOptionB));
        when(examAnswerRepository.findBySessionIdOrderByAnsweredAtAsc(301L)).thenReturn(List.of(savedAnswer));

        ExamSessionDetailResponse response = examSessionService.getDetail(301L);

        assertThat(response.sessionId()).isEqualTo(301L);
        assertThat(response.examId()).isEqualTo(88L);
        assertThat(response.studentId()).isEqualTo(7L);
        assertThat(response.examTitle()).isEqualTo("Database Final Exam");
        assertThat(response.generatedPaperId()).isEqualTo(201L);
        assertThat(response.durationMinutes()).isEqualTo(120);
        assertThat(response.questionCount()).isEqualTo(2);
        assertThat(response.startedAt()).isEqualTo(startedAt);
        assertThat(response.expectedEndAt()).isEqualTo(examEndTime);
        assertThat(response.status()).isEqualTo("IN_PROGRESS");
        assertThat(response.submitLocked()).isFalse();
        assertThat(response.remainingSeconds()).isBetween(0, (int) Duration.between(LocalDateTime.now(), examEndTime).getSeconds());
        assertThat(response.questions()).hasSize(2);

        ExamSessionQuestionResponse firstResponse = response.questions().get(0);
        assertThat(firstResponse.questionId()).isEqualTo(9001L);
        assertThat(firstResponse.displayOrder()).isEqualTo(1);
        assertThat(firstResponse.score()).isEqualByComparingTo("5.00");
        assertThat(firstResponse.stem()).isEqualTo("What is 2 + 2?");
        assertThat(firstResponse.savedAnswer()).isEqualTo("B");
        assertThat(firstResponse.answeredAt()).isEqualTo(answeredAt);
        assertThat(firstResponse.options()).extracting(ExamSessionQuestionResponse.OptionResponse::optionLabel)
                .containsExactly("A", "B");
        assertThat(firstResponse.options()).extracting(ExamSessionQuestionResponse.OptionResponse::optionContent)
                .containsExactly("3", "4");

        ExamSessionQuestionResponse secondResponse = response.questions().get(1);
        assertThat(secondResponse.questionId()).isEqualTo(9002L);
        assertThat(secondResponse.savedAnswer()).isNull();
        assertThat(secondResponse.options()).extracting(ExamSessionQuestionResponse.OptionResponse::optionLabel)
                .containsExactly("A", "B");
    }

    @Test
    void shouldReturnZeroRemainingSecondsForSubmittedSessionDetail() {
        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO"
        );
        exam.setId(88L);

        GeneratedPaper generatedPaper = GeneratedPaper.create(
                7L,
                "teacher1",
                new BigDecimal("100.00"),
                new BigDecimal("0.9234"),
                3,
                1,
                120,
                "GENERATED"
        );
        generatedPaper.setId(201L);

        ExamSession session = ExamSession.create(
                88L,
                7L,
                "SUBMITTED",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                LocalDateTime.parse("2026-04-20T10:45:00"),
                5400
        );
        session.setId(301L);

        GeneratedPaperQuestion paperQuestion = GeneratedPaperQuestion.create(201L, 9001L, 1, new BigDecimal("5.00"));
        Question question = Question.create(1L, "SINGLE_CHOICE", "What is 2 + 2?", "EASY", "PUBLISHED", new BigDecimal("5.00"), new BigDecimal("0.10"));
        question.setId(9001L);

        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));
        when(examRepository.findById(88L)).thenReturn(Optional.of(exam));
        when(generatedPaperRepository.findById(201L)).thenReturn(Optional.of(generatedPaper));
        when(generatedPaperQuestionRepository.findByGeneratedPaperIdOrderByDisplayOrderAsc(201L))
                .thenReturn(List.of(paperQuestion));
        when(questionRepository.findAllById(List.of(9001L))).thenReturn(List.of(question));
        when(questionOptionRepository.findByQuestionIdInOrderByQuestionIdAscOptionLabelAsc(List.of(9001L)))
                .thenReturn(List.of(questionOption(9001L, "A", "3"), questionOption(9001L, "B", "4")));
        when(examAnswerRepository.findBySessionIdOrderByAnsweredAtAsc(301L)).thenReturn(List.of());

        ExamSessionDetailResponse response = examSessionService.getDetail(301L);

        assertThat(response.expectedEndAt()).isEqualTo(LocalDateTime.parse("2026-04-20T10:45:00"));
        assertThat(response.submitLocked()).isTrue();
        assertThat(response.remainingSeconds()).isZero();
    }

    @Test
    void shouldRejectMissingSessionWhenReadingDetail() {
        when(examSessionRepository.findById(301L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> examSessionService.getDetail(301L))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessage("Exam session not found: 301");
    }

    private Integer expectedRemainingSeconds(LocalDateTime startedAt, LocalDateTime expectedEndAt) {
        long seconds = Duration.between(startedAt, expectedEndAt).toSeconds();
        return (int) Math.max(seconds, 0L);
    }

    private QuestionOption questionOption(Long questionId, String label, String content) {
        try {
            java.lang.reflect.Constructor<QuestionOption> constructor = QuestionOption.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            QuestionOption option = constructor.newInstance();
            option.setQuestionId(questionId);
            option.setOptionLabel(label);
            option.setOptionContent(content);
            option.setCorrect(Boolean.FALSE);
            return option;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to create QuestionOption for test", exception);
        }
    }
}
