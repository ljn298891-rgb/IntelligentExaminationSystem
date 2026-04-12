package com.example.intelligentexaminationsystem.analytics.recommendation;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class AdaptiveDifficultyRecommendationStrategy implements RecommendationStrategy {

    private static final String STRATEGY_CODE = "adaptive-difficulty";
    private static final String STRATEGY_VERSION = "v1";
    private static final BigDecimal VERY_WEAK_THRESHOLD = new BigDecimal("0.40");

    @Override
    public RecommendationGroup recommend(KnowledgeRecommendationRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        Objects.requireNonNull(request.mastery(), "mastery must not be null");
        Objects.requireNonNull(request.candidates(), "candidates must not be null");

        DifficultyPlan difficultyPlan = difficultyPlan(request.mastery().getMasteryScore());

        List<QuestionCandidate> filteredCandidates = request.candidates().stream()
                .filter(candidate -> !candidate.appearedInLatestExam())
                .sorted(candidateComparator(difficultyPlan))
                .collect(Collectors.toCollection(ArrayList::new));

        List<Long> questionIds = filteredCandidates.stream()
                .limit(request.limit())
                .map(QuestionCandidate::questionId)
                .toList();

        return new RecommendationGroup(
                request.mastery().getKnowledgeId(),
                STRATEGY_CODE,
                STRATEGY_VERSION,
                difficultyPlan.masteryBand(),
                difficultyPlan.difficultyPolicy(),
                questionIds
        );
    }

    private Comparator<QuestionCandidate> candidateComparator(DifficultyPlan difficultyPlan) {
        return Comparator
                .comparingInt((QuestionCandidate candidate) -> candidate.answeredBefore() ? 1 : 0)
                .thenComparingInt(candidate -> difficultyPlan.priorityOf(normalizeDifficulty(candidate.difficulty())))
                .thenComparing(QuestionCandidate::questionId);
    }

    private DifficultyPlan difficultyPlan(BigDecimal masteryScore) {
        if (masteryScore.compareTo(VERY_WEAK_THRESHOLD) < 0) {
            return new DifficultyPlan(
                    "LT_0_40",
                    "LOW_THEN_MEDIUM",
                    List.of("LOW", "MEDIUM", "HIGH")
            );
        }
        return new DifficultyPlan(
                "0_40_TO_0_59",
                "MEDIUM_THEN_LOW",
                List.of("MEDIUM", "LOW", "HIGH")
        );
    }

    private String normalizeDifficulty(String difficulty) {
        return difficulty == null ? "" : difficulty.trim().toUpperCase();
    }

    private record DifficultyPlan(String masteryBand, String difficultyPolicy, List<String> priorities) {

        private int priorityOf(String difficulty) {
            int index = priorities.indexOf(difficulty);
            return index >= 0 ? index : priorities.size();
        }
    }
}
