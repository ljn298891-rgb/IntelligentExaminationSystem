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
import com.example.intelligentexaminationsystem.domain.question.QuestionOption;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LearnerAnalyticsService {

    private static final String RECOMMENDATION_TYPE = "PRACTICE";
    private static final String RECOMMENDATION_STATUS = "ACTIVE";
    private static final String RECOMMENDATION_REASON =
            "This knowledge point shows low recent mastery. The recommended questions focus on reinforcing the weak area with gradually appropriate difficulty.";

    private final ExamSessionRepository examSessionRepository;
    private final ExamRepository examRepository;
    private final ExamRecordRepository examRecordRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final GeneratedPaperQuestionRepository generatedPaperQuestionRepository;
    private final QuestionKnowledgeRepository questionKnowledgeRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final LearnerAnalysisSnapshotRepository learnerAnalysisSnapshotRepository;
    private final LearnerProfileRepository learnerProfileRepository;
    private final LearnerKnowledgeMasteryRepository learnerKnowledgeMasteryRepository;
    private final LearnerRecommendationRepository learnerRecommendationRepository;
    private final LearnerMasteryService learnerMasteryService;
    private final RecommendationStrategy recommendationStrategy;

    public LearnerAnalyticsService(ExamSessionRepository examSessionRepository,
                                   ExamRepository examRepository,
                                   ExamRecordRepository examRecordRepository,
                                   ExamAnswerRepository examAnswerRepository,
                                   GeneratedPaperQuestionRepository generatedPaperQuestionRepository,
                                   QuestionKnowledgeRepository questionKnowledgeRepository,
                                   QuestionRepository questionRepository,
                                   QuestionOptionRepository questionOptionRepository,
                                   LearnerAnalysisSnapshotRepository learnerAnalysisSnapshotRepository,
                                   LearnerProfileRepository learnerProfileRepository,
                                   LearnerKnowledgeMasteryRepository learnerKnowledgeMasteryRepository,
                                   LearnerRecommendationRepository learnerRecommendationRepository,
                                   LearnerMasteryService learnerMasteryService,
                                   RecommendationStrategy recommendationStrategy) {
        this.examSessionRepository = examSessionRepository;
        this.examRepository = examRepository;
        this.examRecordRepository = examRecordRepository;
        this.examAnswerRepository = examAnswerRepository;
        this.generatedPaperQuestionRepository = generatedPaperQuestionRepository;
        this.questionKnowledgeRepository = questionKnowledgeRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.learnerAnalysisSnapshotRepository = learnerAnalysisSnapshotRepository;
        this.learnerProfileRepository = learnerProfileRepository;
        this.learnerKnowledgeMasteryRepository = learnerKnowledgeMasteryRepository;
        this.learnerRecommendationRepository = learnerRecommendationRepository;
        this.learnerMasteryService = learnerMasteryService;
        this.recommendationStrategy = recommendationStrategy;
    }

    @Transactional
    public Long analyzeAfterSubmission(Long sessionId) {
        if (learnerAnalysisSnapshotRepository.findBySessionId(sessionId).isPresent()) {
            throw new IllegalStateException("Learner analytics already exists for session: " + sessionId);
        }

        ExamSession session = examSessionRepository.findById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Exam session not found: " + sessionId));
        Exam exam = examRepository.findById(session.getExamId())
                .orElseThrow(() -> new NoSuchElementException("Exam not found: " + session.getExamId()));
        ExamRecord examRecord = examRecordRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Exam record not found for session: " + sessionId));

        List<ExamAnswer> answers = examAnswerRepository.findBySessionIdOrderByAnsweredAtAsc(sessionId);
        List<GeneratedPaperQuestion> paperQuestions =
                generatedPaperQuestionRepository.findByGeneratedPaperIdOrderByDisplayOrderAsc(exam.getGeneratedPaperId());

        Map<Long, GeneratedPaperQuestion> paperQuestionByQuestionId = paperQuestions.stream()
                .collect(Collectors.toMap(GeneratedPaperQuestion::getQuestionId, paperQuestion -> paperQuestion));
        List<Long> questionIds = paperQuestions.stream()
                .map(GeneratedPaperQuestion::getQuestionId)
                .toList();
        Map<Long, List<QuestionKnowledge>> mappingsByQuestionId = questionKnowledgeRepository.findByQuestionIdIn(questionIds).stream()
                .collect(Collectors.groupingBy(QuestionKnowledge::getQuestionId));

        List<LearnerMasteryService.AnsweredQuestionContribution> contributions = new ArrayList<>();
        for (ExamAnswer answer : answers) {
            GeneratedPaperQuestion paperQuestion = paperQuestionByQuestionId.get(answer.getQuestionId());
            if (paperQuestion == null) {
                continue;
            }
            List<QuestionKnowledge> mappings = mappingsByQuestionId.get(answer.getQuestionId());
            if (mappings == null || mappings.isEmpty()) {
                continue;
            }
            contributions.add(new LearnerMasteryService.AnsweredQuestionContribution(
                    answer.getQuestionId(),
                    isCorrect(answer),
                    paperQuestion.getScore(),
                    mappings
            ));
        }

        List<LearnerKnowledgeMastery> existingMasteries =
                learnerKnowledgeMasteryRepository.findByStudentIdOrderByMasteryScoreAsc(session.getStudentId());
        List<LearnerKnowledgeMastery> mergedMasteries = learnerMasteryService.mergeMastery(
                session.getStudentId(),
                sessionId,
                examRecord.getSubmittedAt(),
                contributions,
                existingMasteries
        );

        BigDecimal overallMastery = calculateOverallMastery(mergedMasteries);
        long weakKnowledgeCount = mergedMasteries.stream()
                .filter(LearnerKnowledgeMastery::getWeak)
                .count();

        LearnerAnalysisSnapshot snapshot = LearnerAnalysisSnapshot.create(
                sessionId,
                session.getStudentId(),
                examRecord.getId(),
                examRecord.getTotalScore(),
                overallMastery,
                Math.toIntExact(weakKnowledgeCount),
                examRecord.getSubmittedAt()
        );
        LearnerAnalysisSnapshot savedSnapshot = learnerAnalysisSnapshotRepository.save(snapshot);

        LearnerProfile existingProfile = learnerProfileRepository.findByStudentId(session.getStudentId())
                .orElse(null);
        learnerProfileRepository.save(buildUpdatedProfile(session.getStudentId(), examRecord.getTotalScore(), overallMastery, Math.toIntExact(weakKnowledgeCount), examRecord.getSubmittedAt(), existingProfile));
        learnerKnowledgeMasteryRepository.saveAll(mergedMasteries);

        List<LearnerRecommendation> recommendations = buildRecommendations(
                savedSnapshot.getId(),
                session,
                paperQuestions,
                mergedMasteries
        );
        learnerRecommendationRepository.saveAll(recommendations);
        return savedSnapshot.getId();
    }

    private boolean isCorrect(ExamAnswer answer) {
        if (answer.getCorrect() != null) {
            return answer.getCorrect();
        }
        Optional<QuestionOption> correctOption = questionOptionRepository.findFirstByQuestionIdAndCorrectTrue(answer.getQuestionId());
        return correctOption.isPresent()
                && answer.getAnswerContent() != null
                && correctOption.get().getOptionLabel().equals(answer.getAnswerContent().trim());
    }

    private LearnerProfile buildUpdatedProfile(Long studentId,
                                               BigDecimal latestScore,
                                               BigDecimal overallMastery,
                                               int weakKnowledgeCount,
                                               LocalDateTime analyzedAt,
                                               LearnerProfile existingProfile) {
        int totalExamCount = existingProfile == null ? 1 : existingProfile.getTotalExamCount() + 1;
        BigDecimal avgScore = existingProfile == null
                ? latestScore
                : existingProfile.getAvgScore()
                .multiply(BigDecimal.valueOf(existingProfile.getTotalExamCount()))
                .add(latestScore)
                .divide(BigDecimal.valueOf(totalExamCount), 2, RoundingMode.HALF_UP);

        LearnerProfile profile = LearnerProfile.create(
                studentId,
                totalExamCount,
                avgScore,
                latestScore,
                overallMastery,
                weakKnowledgeCount,
                analyzedAt
        );
        if (existingProfile != null) {
            profile.setId(existingProfile.getId());
        }
        return profile;
    }

    private BigDecimal calculateOverallMastery(List<LearnerKnowledgeMastery> masteries) {
        BigDecimal totalWeightedScore = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalWeighted = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (LearnerKnowledgeMastery mastery : masteries) {
            totalWeightedScore = totalWeightedScore.add(mastery.getWeightedScore());
            totalWeighted = totalWeighted.add(mastery.getWeightedTotal());
        }
        if (totalWeighted.signum() == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return totalWeightedScore.divide(totalWeighted, 2, RoundingMode.HALF_UP);
    }

    private List<LearnerRecommendation> buildRecommendations(Long snapshotId,
                                                             ExamSession session,
                                                             List<GeneratedPaperQuestion> currentPaperQuestions,
                                                             List<LearnerKnowledgeMastery> mergedMasteries) {
        Set<Long> latestExamQuestionIds = currentPaperQuestions.stream()
                .map(GeneratedPaperQuestion::getQuestionId)
                .collect(Collectors.toSet());
        Set<Long> answeredQuestionIds = historicalAnsweredQuestionIds(session.getStudentId());
        Map<Long, String> difficultyByQuestionId = questionDifficultyMap(questionKnowledgeRepository.findAll());

        List<LearnerRecommendation> recommendations = new ArrayList<>();
        List<LearnerKnowledgeMastery> weakMasteries = mergedMasteries.stream()
                .filter(LearnerKnowledgeMastery::getWeak)
                .sorted(Comparator.comparing(LearnerKnowledgeMastery::getMasteryScore)
                        .thenComparing(LearnerKnowledgeMastery::getWeightedTotal, Comparator.reverseOrder()))
                .toList();

        for (LearnerKnowledgeMastery mastery : weakMasteries) {
            List<RecommendationStrategy.QuestionCandidate> candidates = questionKnowledgeRepository.findAll().stream()
                    .filter(mapping -> mapping.getKnowledgeId().equals(mastery.getKnowledgeId()))
                    .map(QuestionKnowledge::getQuestionId)
                    .distinct()
                    .map(questionId -> new RecommendationStrategy.QuestionCandidate(
                            questionId,
                            difficultyByQuestionId.getOrDefault(questionId, ""),
                            latestExamQuestionIds.contains(questionId),
                            answeredQuestionIds.contains(questionId)
                    ))
                    .toList();

            RecommendationStrategy.RecommendationGroup group = recommendationStrategy.recommend(
                    new RecommendationStrategy.KnowledgeRecommendationRequest(mastery, candidates, 3)
            );

            recommendations.add(LearnerRecommendation.create(
                    snapshotId,
                    session.getStudentId(),
                    mastery.getKnowledgeId(),
                    toJsonArray(group.questionIds()),
                    RECOMMENDATION_TYPE,
                    RECOMMENDATION_REASON,
                    RECOMMENDATION_STATUS,
                    group.strategyCode(),
                    group.strategyVersion(),
                    group.targetMasteryBand(),
                    group.difficultyPolicy(),
                    session.getSubmittedAt()
            ));
        }
        return recommendations;
    }

    private Set<Long> historicalAnsweredQuestionIds(Long studentId) {
        Set<Long> sessionIds = examSessionRepository.findAll().stream()
                .filter(session -> studentId.equals(session.getStudentId()))
                .map(ExamSession::getId)
                .collect(Collectors.toCollection(HashSet::new));

        return examAnswerRepository.findAll().stream()
                .filter(answer -> sessionIds.contains(answer.getSessionId()))
                .map(ExamAnswer::getQuestionId)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private Map<Long, String> questionDifficultyMap(Collection<QuestionKnowledge> allMappings) {
        Set<Long> questionIds = allMappings.stream()
                .map(QuestionKnowledge::getQuestionId)
                .collect(Collectors.toCollection(HashSet::new));

        Map<Long, String> difficultyByQuestionId = new HashMap<>();
        for (Question question : questionRepository.findAllById(questionIds)) {
            difficultyByQuestionId.put(question.getId(), question.getDifficulty());
        }
        return difficultyByQuestionId;
    }

    private String toJsonArray(List<Long> questionIds) {
        return questionIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));
    }
}
