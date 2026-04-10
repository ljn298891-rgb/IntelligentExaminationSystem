package com.example.intelligentexaminationsystem.analytics.service;

import com.example.intelligentexaminationsystem.analytics.recommendation.RecommendationStrategy;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerAnalysisSnapshot;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerKnowledgeMastery;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerProfile;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerRecommendation;
import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.domain.exam.ExamAnswer;
import com.example.intelligentexaminationsystem.domain.exam.ExamRecord;
import com.example.intelligentexaminationsystem.domain.exam.ExamSession;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaperQuestion;
import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerAnalysisSnapshotRepository;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerKnowledgeMasteryRepository;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerProfileRepository;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerRecommendationRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamAnswerRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRecordRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamSessionRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperQuestionRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionKnowledgeRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionOptionRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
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

class LearnerAnalyticsServiceTest {

    private final ExamSessionRepository examSessionRepository = mock(ExamSessionRepository.class);
    private final ExamRepository examRepository = mock(ExamRepository.class);
    private final ExamRecordRepository examRecordRepository = mock(ExamRecordRepository.class);
    private final ExamAnswerRepository examAnswerRepository = mock(ExamAnswerRepository.class);
    private final GeneratedPaperQuestionRepository generatedPaperQuestionRepository = mock(GeneratedPaperQuestionRepository.class);
    private final QuestionKnowledgeRepository questionKnowledgeRepository = mock(QuestionKnowledgeRepository.class);
    private final QuestionRepository questionRepository = mock(QuestionRepository.class);
    private final QuestionOptionRepository questionOptionRepository = mock(QuestionOptionRepository.class);
    private final LearnerAnalysisSnapshotRepository learnerAnalysisSnapshotRepository = mock(LearnerAnalysisSnapshotRepository.class);
    private final LearnerProfileRepository learnerProfileRepository = mock(LearnerProfileRepository.class);
    private final LearnerKnowledgeMasteryRepository learnerKnowledgeMasteryRepository = mock(LearnerKnowledgeMasteryRepository.class);
    private final LearnerRecommendationRepository learnerRecommendationRepository = mock(LearnerRecommendationRepository.class);
    private final LearnerMasteryService learnerMasteryService = mock(LearnerMasteryService.class);
    private final RecommendationStrategy recommendationStrategy = mock(RecommendationStrategy.class);

    private final LearnerAnalyticsService learnerAnalyticsService = new LearnerAnalyticsService(
            examSessionRepository,
            examRepository,
            examRecordRepository,
            examAnswerRepository,
            generatedPaperQuestionRepository,
            questionKnowledgeRepository,
            questionRepository,
            questionOptionRepository,
            learnerAnalysisSnapshotRepository,
            learnerProfileRepository,
            learnerKnowledgeMasteryRepository,
            learnerRecommendationRepository,
            learnerMasteryService,
            recommendationStrategy
    );

    @Test
    void shouldCreateSnapshotUpdateProfilePersistMasteryAndRecommendations() {
        ExamSession session = ExamSession.create(
                88L,
                7L,
                "SUBMITTED",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                LocalDateTime.parse("2026-04-20T10:45:00"),
                5400
        );
        session.setId(301L);

        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO"
        );
        exam.setId(88L);

        ExamRecord record = ExamRecord.create(
                301L,
                new BigDecimal("8.00"),
                new BigDecimal("8.00"),
                BigDecimal.ZERO,
                LocalDateTime.parse("2026-04-20T10:45:00")
        );
        record.setId(991L);

        ExamAnswer firstAnswer = ExamAnswer.create(301L, 9001L, "A", true, LocalDateTime.parse("2026-04-20T09:30:00"));
        ExamAnswer secondAnswer = ExamAnswer.create(301L, 9002L, "B", false, LocalDateTime.parse("2026-04-20T09:40:00"));
        ExamAnswer unmappedAnswer = ExamAnswer.create(301L, 9003L, "C", false, LocalDateTime.parse("2026-04-20T09:50:00"));

        GeneratedPaperQuestion firstPaperQuestion = GeneratedPaperQuestion.create(201L, 9001L, 1, new BigDecimal("5.00"));
        GeneratedPaperQuestion secondPaperQuestion = GeneratedPaperQuestion.create(201L, 9002L, 2, new BigDecimal("5.00"));
        GeneratedPaperQuestion thirdPaperQuestion = GeneratedPaperQuestion.create(201L, 9003L, 3, new BigDecimal("2.00"));

        LearnerProfile existingProfile = LearnerProfile.create(
                7L,
                1,
                new BigDecimal("6.00"),
                new BigDecimal("6.00"),
                new BigDecimal("0.40"),
                1,
                LocalDateTime.parse("2026-04-01T08:00:00")
        );
        existingProfile.setId(501L);

        LearnerKnowledgeMastery mergedMastery = LearnerKnowledgeMastery.create(
                7L,
                101L,
                new BigDecimal("0.50"),
                2,
                301L,
                new BigDecimal("5.00"),
                new BigDecimal("10.00"),
                true,
                LocalDateTime.parse("2026-04-20T10:45:00")
        );

        RecommendationStrategy.RecommendationGroup recommendationGroup =
                new RecommendationStrategy.RecommendationGroup(
                        101L,
                        "adaptive-difficulty",
                        "v1",
                        "0_40_TO_0_59",
                        "MEDIUM_THEN_LOW",
                        List.of(9101L, 9102L)
                );

        when(learnerAnalysisSnapshotRepository.findBySessionId(301L)).thenReturn(Optional.empty());
        when(examSessionRepository.findById(301L)).thenReturn(Optional.of(session));
        when(examRepository.findById(88L)).thenReturn(Optional.of(exam));
        when(examRecordRepository.findBySessionId(301L)).thenReturn(Optional.of(record));
        when(examAnswerRepository.findBySessionIdOrderByAnsweredAtAsc(301L))
                .thenReturn(List.of(firstAnswer, secondAnswer, unmappedAnswer));
        when(generatedPaperQuestionRepository.findByGeneratedPaperIdOrderByDisplayOrderAsc(201L))
                .thenReturn(List.of(firstPaperQuestion, secondPaperQuestion, thirdPaperQuestion));
        when(questionKnowledgeRepository.findByQuestionIdIn(List.of(9001L, 9002L, 9003L)))
                .thenReturn(List.of(
                        QuestionKnowledge.create(9001L, 101L, BigDecimal.ONE),
                        QuestionKnowledge.create(9002L, 101L, BigDecimal.ONE)
                ));
        when(learnerProfileRepository.findByStudentId(7L)).thenReturn(Optional.of(existingProfile));
        when(learnerKnowledgeMasteryRepository.findByStudentIdOrderByMasteryScoreAsc(7L)).thenReturn(List.of());
        when(questionKnowledgeRepository.findAll()).thenReturn(List.of(
                QuestionKnowledge.create(9101L, 101L, BigDecimal.ONE),
                QuestionKnowledge.create(9102L, 101L, BigDecimal.ONE)
        ));

        Question recommendedLow = Question.create(10L, "SINGLE_CHOICE", "Question 9101", "LOW", "PUBLISHED", new BigDecimal("5.00"), null);
        recommendedLow.setId(9101L);
        Question recommendedMedium = Question.create(10L, "SINGLE_CHOICE", "Question 9102", "MEDIUM", "PUBLISHED", new BigDecimal("5.00"), null);
        recommendedMedium.setId(9102L);
        when(questionRepository.findAllById(List.of(9101L, 9102L))).thenReturn(List.of(recommendedLow, recommendedMedium));

        ExamSession previousSession = ExamSession.create(
                77L,
                7L,
                "SUBMITTED",
                LocalDateTime.parse("2026-04-10T09:15:00"),
                LocalDateTime.parse("2026-04-10T10:15:00"),
                3600
        );
        previousSession.setId(201L);
        when(examSessionRepository.findAll()).thenReturn(List.of(session, previousSession));

        ExamAnswer previousAnswer = ExamAnswer.create(201L, 9201L, "A", true, LocalDateTime.parse("2026-04-10T09:20:00"));
        when(examAnswerRepository.findAll()).thenReturn(List.of(firstAnswer, secondAnswer, unmappedAnswer, previousAnswer));

        when(learnerMasteryService.mergeMastery(any(), any(), any(), any(), any())).thenReturn(List.of(mergedMastery));
        when(recommendationStrategy.recommend(any())).thenReturn(recommendationGroup);
        when(learnerAnalysisSnapshotRepository.save(any(LearnerAnalysisSnapshot.class))).thenAnswer(invocation -> {
            LearnerAnalysisSnapshot snapshot = invocation.getArgument(0);
            snapshot.setId(801L);
            return snapshot;
        });
        when(learnerProfileRepository.save(any(LearnerProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(learnerKnowledgeMasteryRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(learnerRecommendationRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Long snapshotId = learnerAnalyticsService.analyzeAfterSubmission(301L);

        assertThat(snapshotId).isEqualTo(801L);

        ArgumentCaptor<List<LearnerMasteryService.AnsweredQuestionContribution>> contributionCaptor = ArgumentCaptor.forClass(List.class);
        verify(learnerMasteryService).mergeMastery(
                org.mockito.ArgumentMatchers.eq(7L),
                org.mockito.ArgumentMatchers.eq(301L),
                org.mockito.ArgumentMatchers.eq(record.getSubmittedAt()),
                contributionCaptor.capture(),
                org.mockito.ArgumentMatchers.anyList()
        );
        assertThat(contributionCaptor.getValue()).hasSize(2);
        assertThat(contributionCaptor.getValue()).extracting(LearnerMasteryService.AnsweredQuestionContribution::questionId)
                .containsExactly(9001L, 9002L);

        ArgumentCaptor<LearnerAnalysisSnapshot> snapshotCaptor = ArgumentCaptor.forClass(LearnerAnalysisSnapshot.class);
        verify(learnerAnalysisSnapshotRepository).save(snapshotCaptor.capture());
        assertThat(snapshotCaptor.getValue().getSessionId()).isEqualTo(301L);
        assertThat(snapshotCaptor.getValue().getExamRecordId()).isEqualTo(991L);
        assertThat(snapshotCaptor.getValue().getTotalScore()).isEqualByComparingTo("8.00");
        assertThat(snapshotCaptor.getValue().getOverallMastery()).isEqualByComparingTo("0.50");
        assertThat(snapshotCaptor.getValue().getWeakKnowledgeCount()).isEqualTo(1);

        ArgumentCaptor<LearnerProfile> profileCaptor = ArgumentCaptor.forClass(LearnerProfile.class);
        verify(learnerProfileRepository).save(profileCaptor.capture());
        assertThat(profileCaptor.getValue().getStudentId()).isEqualTo(7L);
        assertThat(profileCaptor.getValue().getTotalExamCount()).isEqualTo(2);
        assertThat(profileCaptor.getValue().getAvgScore()).isEqualByComparingTo("7.00");
        assertThat(profileCaptor.getValue().getLatestScore()).isEqualByComparingTo("8.00");
        assertThat(profileCaptor.getValue().getOverallMastery()).isEqualByComparingTo("0.50");
        assertThat(profileCaptor.getValue().getWeakKnowledgeCount()).isEqualTo(1);

        ArgumentCaptor<List<LearnerRecommendation>> recommendationCaptor = ArgumentCaptor.forClass(List.class);
        verify(learnerRecommendationRepository).saveAll(recommendationCaptor.capture());
        assertThat(recommendationCaptor.getValue()).hasSize(1);
        assertThat(recommendationCaptor.getValue().get(0).getSnapshotId()).isEqualTo(801L);
        assertThat(recommendationCaptor.getValue().get(0).getKnowledgeId()).isEqualTo(101L);
        assertThat(recommendationCaptor.getValue().get(0).getQuestionIdsJson()).isEqualTo("[9101,9102]");
        assertThat(recommendationCaptor.getValue().get(0).getRecommendationType()).isEqualTo("PRACTICE");
        assertThat(recommendationCaptor.getValue().get(0).getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    void shouldRejectDuplicateAnalyticsForSameSession() {
        LearnerAnalysisSnapshot existingSnapshot = LearnerAnalysisSnapshot.create(
                301L,
                7L,
                991L,
                new BigDecimal("8.00"),
                new BigDecimal("0.50"),
                1,
                LocalDateTime.parse("2026-04-20T10:45:00")
        );
        existingSnapshot.setId(801L);

        when(learnerAnalysisSnapshotRepository.findBySessionId(301L)).thenReturn(Optional.of(existingSnapshot));

        assertThatThrownBy(() -> learnerAnalyticsService.analyzeAfterSubmission(301L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Learner analytics already exists for session: 301");

        verify(learnerAnalysisSnapshotRepository, never()).save(any(LearnerAnalysisSnapshot.class));
        verify(learnerProfileRepository, never()).save(any(LearnerProfile.class));
        verify(learnerKnowledgeMasteryRepository, never()).saveAll(any());
        verify(learnerRecommendationRepository, never()).saveAll(any());
    }
}
