package com.example.intelligentexaminationsystem.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminDashboardSummaryResponse(
        long knowledgePointCount,
        long questionCount,
        long templateCount,
        long generatedPaperCount,
        long examCount,
        LearnerProfileSummary latestLearnerProfile
) {

    public record LearnerProfileSummary(
            Long studentId,
            Integer totalExamCount,
            BigDecimal avgScore,
            BigDecimal latestScore,
            BigDecimal overallMastery,
            Integer weakKnowledgeCount,
            LocalDateTime lastAnalyzedAt
    ) {
    }
}
