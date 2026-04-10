package com.example.intelligentexaminationsystem.exam.service;

import com.example.intelligentexaminationsystem.analytics.service.LearnerAnalyticsService;
import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.domain.exam.ExamAnswer;
import com.example.intelligentexaminationsystem.domain.exam.ExamSession;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSubmissionResponse;
import com.example.intelligentexaminationsystem.exam.dto.SaveAnswerRequest;
import com.example.intelligentexaminationsystem.exam.dto.SubmitExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.StartExamRequest;
import com.example.intelligentexaminationsystem.repository.exam.ExamAnswerRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@Service
public class ExamSessionService {

    private static final String ACTIVE_STATUS = "IN_PROGRESS";

    private final ExamRepository examRepository;
    private final ExamSessionRepository examSessionRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final ExamRuntimeStateService examRuntimeStateService;
    private final ExamScoringService examScoringService;
    private final LearnerAnalyticsService learnerAnalyticsService;

    public ExamSessionService(ExamRepository examRepository,
                              ExamSessionRepository examSessionRepository,
                              ExamAnswerRepository examAnswerRepository,
                              ExamRuntimeStateService examRuntimeStateService,
                              ExamScoringService examScoringService,
                              LearnerAnalyticsService learnerAnalyticsService) {
        this.examRepository = examRepository;
        this.examSessionRepository = examSessionRepository;
        this.examAnswerRepository = examAnswerRepository;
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
}
