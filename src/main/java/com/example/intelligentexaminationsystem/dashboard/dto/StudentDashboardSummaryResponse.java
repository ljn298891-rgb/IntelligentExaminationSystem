package com.example.intelligentexaminationsystem.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StudentDashboardSummaryResponse(
        Long studentId,
        long availableExamCount,
        LearnerResultSummary latestResult,
        LatestRecommendationSummary latestRecommendation
) {

    public record LearnerResultSummary(
            Integer totalExamCount,
            BigDecimal avgScore,
            BigDecimal latestScore,
            BigDecimal overallMastery,
            Integer weakKnowledgeCount,
            LocalDateTime lastAnalyzedAt
    ) {
    }

    public record LatestRecommendationSummary(
            Long snapshotId,
            Integer recommendationCount,
            LocalDateTime generatedAt
    ) {
    }
}
