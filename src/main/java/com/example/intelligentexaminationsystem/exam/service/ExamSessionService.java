package com.example.intelligentexaminationsystem.exam.service;

import com.example.intelligentexaminationsystem.analytics.service.LearnerAnalyticsService;
import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.domain.exam.ExamAnswer;
import com.example.intelligentexaminationsystem.domain.exam.ExamSession;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaper;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaperQuestion;
import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionOption;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionDetailResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionQuestionResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSubmissionResponse;
import com.example.intelligentexaminationsystem.exam.dto.SaveAnswerRequest;
import com.example.intelligentexaminationsystem.exam.dto.SubmitExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.StartExamRequest;
import com.example.intelligentexaminationsystem.repository.exam.ExamAnswerRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamSessionRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperQuestionRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionOptionRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class ExamSessionService {

    private static final String ACTIVE_STATUS = "IN_PROGRESS";

    private final ExamRepository examRepository;
    private final ExamSessionRepository examSessionRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final GeneratedPaperRepository generatedPaperRepository;
    private final GeneratedPaperQuestionRepository generatedPaperQuestionRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final ExamRuntimeStateService examRuntimeStateService;
    private final ExamScoringService examScoringService;
    private final LearnerAnalyticsService learnerAnalyticsService;

    public ExamSessionService(ExamRepository examRepository,
                              ExamSessionRepository examSessionRepository,
                              ExamAnswerRepository examAnswerRepository,
                              GeneratedPaperRepository generatedPaperRepository,
                              GeneratedPaperQuestionRepository generatedPaperQuestionRepository,
                              QuestionRepository questionRepository,
                              QuestionOptionRepository questionOptionRepository,
                              ExamRuntimeStateService examRuntimeStateService,
                              ExamScoringService examScoringService,
                              LearnerAnalyticsService learnerAnalyticsService) {
        this.examRepository = examRepository;
        this.examSessionRepository = examSessionRepository;
        this.examAnswerRepository = examAnswerRepository;
        this.generatedPaperRepository = generatedPaperRepository;
        this.generatedPaperQuestionRepository = generatedPaperQuestionRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.examRuntimeStateService = examRuntimeStateService;
        this.examScoringService = examScoringService;
        this.learnerAnalyticsService = learnerAnalyticsService;
    }

    @Transactional
    public ExamSessionResponse start(StartExamRequest request) {
        Exam exam = examRepository.findById(request.examId())
                .orElseThrow(() -> new NoSuchElementException("Exam not found: " + request.examId()));

        ExamSession session = examSessionRepository.findByExamIdAndStudentId(request.examId(), request.studentId())
                .orElseGet(() -> createSession(request, exam));

        LocalDateTime startedAt = session.getStartedAt();
        LocalDateTime expectedEndAt = exam.getEndTime() != null
                ? exam.getEndTime()
                : startedAt.plusSeconds(session.getRemainingSeconds());
        examRuntimeStateService.saveSessionState(session.getId(), session.getStatus(), startedAt, expectedEndAt, false);
        return toResponse(session);
    }

    @Transactional
    public void saveAnswer(Long sessionId, SaveAnswerRequest request) {
        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Exam session not found: " + sessionId));

        if (!isActiveSession(session)) {
            throw new IllegalStateException("Exam session is not active: " + sessionId);
        }

        LocalDateTime answeredAt = LocalDateTime.now();
        ExamAnswer answer = examAnswerRepository.findBySessionIdAndQuestionId(sessionId, request.questionId())
                .orElseGet(() -> ExamAnswer.create(sessionId, request.questionId(), request.answerContent(), null, answeredAt));
        answer.setSessionId(sessionId);
        answer.setQuestionId(request.questionId());
        answer.setAnswerContent(request.answerContent());
        answer.setCorrect(null);
        answer.setAnsweredAt(answeredAt);
        examAnswerRepository.save(answer);
    }

    @Transactional(readOnly = true)
    public ExamSessionDetailResponse getDetail(Long sessionId) {
        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Exam session not found: " + sessionId));
        Exam exam = examRepository.findById(session.getExamId())
                .orElseThrow(() -> new NoSuchElementException("Exam not found: " + session.getExamId()));
        GeneratedPaper generatedPaper = generatedPaperRepository.findById(exam.getGeneratedPaperId())
                .orElseThrow(() -> new NoSuchElementException("Generated paper not found: " + exam.getGeneratedPaperId()));

        List<GeneratedPaperQuestion> generatedPaperQuestions =
                generatedPaperQuestionRepository.findByGeneratedPaperIdOrderByDisplayOrderAsc(generatedPaper.getId());
        List<Long> questionIds = generatedPaperQuestions.stream()
                .map(GeneratedPaperQuestion::getQuestionId)
                .toList();

        Map<Long, Question> questionMap = StreamSupport.stream(questionRepository.findAllById(questionIds).spliterator(), false)
                .collect(Collectors.toMap(Question::getId, Function.identity()));
        Map<Long, ExamAnswer> answerMap = examAnswerRepository.findBySessionIdOrderByAnsweredAtAsc(sessionId).stream()
                .collect(Collectors.toMap(
                        ExamAnswer::getQuestionId,
                        Function.identity(),
                        (first, second) -> second
                ));
        Map<Long, List<QuestionOption>> optionsByQuestionId = questionOptionRepository
                .findByQuestionIdInOrderByQuestionIdAscOptionLabelAsc(questionIds)
                .stream()
                .collect(Collectors.groupingBy(QuestionOption::getQuestionId));

        List<ExamSessionQuestionResponse> questionResponses = generatedPaperQuestions.stream()
                .map(generatedPaperQuestion -> toQuestionResponse(
                        generatedPaperQuestion,
                        questionMap.get(generatedPaperQuestion.getQuestionId()),
                        answerMap.get(generatedPaperQuestion.getQuestionId()),
                        optionsByQuestionId.getOrDefault(generatedPaperQuestion.getQuestionId(), List.of())
                ))
                .toList();

        LocalDateTime expectedEndAt = session.getSubmittedAt() != null
                ? session.getSubmittedAt()
                : resolveExpectedEndAt(session, exam);
        boolean submitLocked = isSubmitLocked(session, expectedEndAt);
        int remainingSeconds = calculateRemainingSecondsForDetail(expectedEndAt, session.getSubmittedAt());

        return new ExamSessionDetailResponse(
                session.getId(),
                session.getExamId(),
                session.getStudentId(),
                exam.getName(),
                generatedPaper.getId(),
                generatedPaper.getDurationMinutes(),
                generatedPaper.getQuestionCount(),
                session.getStartedAt(),
                expectedEndAt,
                session.getStatus(),
                submitLocked,
                remainingSeconds,
                questionResponses
        );
    }

    @Transactional
    public ExamSubmissionResponse submit(Long sessionId, SubmitExamRequest request) {
        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Exam session not found: " + sessionId));

        if (!isActiveSession(session)) {
            throw new IllegalStateException("Exam session is not active: " + sessionId);
        }

        ExamSubmissionResponse response = examScoringService.scoreAndPersist(session);
        session.setStatus(response.status());
        session.setSubmittedAt(response.submittedAt());
        examSessionRepository.save(session);
        Long analysisSnapshotId = learnerAnalyticsService.analyzeAfterSubmission(sessionId);
        examRuntimeStateService.saveSessionState(
                sessionId,
                response.status(),
                session.getStartedAt(),
                response.submittedAt(),
                true
        );
        return new ExamSubmissionResponse(
                response.sessionId(),
                response.examId(),
                response.studentId(),
                response.status(),
                response.totalScore(),
                response.objectiveScore(),
                response.subjectiveScore(),
                response.submittedAt(),
                analysisSnapshotId
        );
    }

    private ExamSession createSession(StartExamRequest request, Exam exam) {
        LocalDateTime startedAt = LocalDateTime.now();
        int remainingSeconds = calculateRemainingSeconds(startedAt, exam.getEndTime());
        ExamSession session = ExamSession.create(
                request.examId(),
                request.studentId(),
                ACTIVE_STATUS,
                startedAt,
                null,
                remainingSeconds
        );
        return examSessionRepository.save(session);
    }

    private int calculateRemainingSeconds(LocalDateTime startedAt, LocalDateTime examEndTime) {
        if (examEndTime == null) {
            return 0;
        }
        long seconds = Duration.between(startedAt, examEndTime).getSeconds();
        return (int) Math.max(0, seconds);
    }

    private boolean isActiveSession(ExamSession session) {
        return ACTIVE_STATUS.equals(session.getStatus()) && session.getSubmittedAt() == null;
    }

    private ExamSessionResponse toResponse(ExamSession session) {
        return new ExamSessionResponse(
                session.getId(),
                session.getExamId(),
                session.getStudentId(),
                session.getStatus(),
                session.getStartedAt(),
                session.getSubmittedAt(),
                session.getRemainingSeconds()
        );
    }

    private ExamSessionQuestionResponse toQuestionResponse(GeneratedPaperQuestion generatedPaperQuestion,
                                                           Question question,
                                                           ExamAnswer answer,
                                                           List<QuestionOption> questionOptions) {
        if (question == null) {
            throw new NoSuchElementException("Question not found: " + generatedPaperQuestion.getQuestionId());
        }

        List<ExamSessionQuestionResponse.OptionResponse> optionResponses = questionOptions.stream()
                .sorted(Comparator.comparing(QuestionOption::getOptionLabel))
                .map(option -> new ExamSessionQuestionResponse.OptionResponse(
                        option.getOptionLabel(),
                        option.getOptionContent()
                ))
                .toList();

        return new ExamSessionQuestionResponse(
                question.getId(),
                generatedPaperQuestion.getDisplayOrder(),
                generatedPaperQuestion.getScore(),
                question.getType(),
                question.getStem(),
                question.getDifficulty(),
                answer == null ? null : answer.getAnswerContent(),
                answer == null ? null : answer.getAnsweredAt(),
                optionResponses
        );
    }

    private LocalDateTime resolveExpectedEndAt(ExamSession session, Exam exam) {
        if (exam.getEndTime() != null) {
            return exam.getEndTime();
        }
        return session.getStartedAt() == null
                ? null
                : session.getStartedAt().plusSeconds(Math.max(session.getRemainingSeconds(), 0));
    }

    private int calculateRemainingSecondsForDetail(LocalDateTime expectedEndAt, LocalDateTime submittedAt) {
        if (submittedAt != null || expectedEndAt == null) {
            return 0;
        }
        return (int) Math.max(Duration.between(LocalDateTime.now(), expectedEndAt).getSeconds(), 0);
    }

    private boolean isSubmitLocked(ExamSession session, LocalDateTime expectedEndAt) {
        if (session.getSubmittedAt() != null) {
            return true;
        }
        if (!ACTIVE_STATUS.equals(session.getStatus())) {
            return true;
        }
        return expectedEndAt != null && !LocalDateTime.now().isBefore(expectedEndAt);
    }
}
