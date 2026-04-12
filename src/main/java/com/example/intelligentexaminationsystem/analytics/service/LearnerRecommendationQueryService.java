package com.example.intelligentexaminationsystem.analytics.service;

import com.example.intelligentexaminationsystem.analytics.dto.LatestLearnerRecommendationsResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerRecommendationItemResponse;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerAnalysisSnapshot;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerRecommendation;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerAnalysisSnapshotRepository;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerRecommendationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class LearnerRecommendationQueryService {

    private final LearnerAnalysisSnapshotRepository learnerAnalysisSnapshotRepository;
    private final LearnerRecommendationRepository learnerRecommendationRepository;

    public LearnerRecommendationQueryService(LearnerAnalysisSnapshotRepository learnerAnalysisSnapshotRepository,
                                             LearnerRecommendationRepository learnerRecommendationRepository) {
        this.learnerAnalysisSnapshotRepository = learnerAnalysisSnapshotRepository;
        this.learnerRecommendationRepository = learnerRecommendationRepository;
    }

    public LatestLearnerRecommendationsResponse getLatestRecommendations(Long studentId) {
        LearnerAnalysisSnapshot snapshot = learnerAnalysisSnapshotRepository.findByStudentIdOrderByGeneratedAtDesc(studentId).stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Learner recommendations not found: " + studentId));

        List<LearnerRecommendationItemResponse> recommendations =
                learnerRecommendationRepository.findBySnapshotIdOrderByIdAsc(snapshot.getId()).stream()
                        .map(recommendation -> new LearnerRecommendationItemResponse(
                                recommendation.getKnowledgeId(),
                                recommendation.getRecommendationType(),
                                recommendation.getStatus(),
                                recommendation.getReasonText(),
                                recommendation.getStrategyCode(),
                                recommendation.getStrategyVersion(),
                                recommendation.getTargetMasteryBand(),
                                recommendation.getDifficultyPolicy(),
                                parseQuestionIds(recommendation.getQuestionIdsJson())
                        ))
                        .toList();

        return new LatestLearnerRecommendationsResponse(snapshot.getId(), recommendations);
    }

    private List<Long> parseQuestionIds(String questionIdsJson) {
        String trimmed = questionIdsJson == null ? "" : questionIdsJson.trim();
        if (trimmed.length() < 2 || "[]".equals(trimmed)) {
            return List.of();
        }
        String body = trimmed.substring(1, trimmed.length() - 1);
        return java.util.Arrays.stream(body.split(","))
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .map(Long::valueOf)
                .toList();
    }
}
