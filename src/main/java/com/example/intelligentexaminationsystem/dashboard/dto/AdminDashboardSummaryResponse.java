package com.example.intelligentexaminationsystem.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminDashboardSummaryResponse(
        long userCount,
        long teacherCount,
        long studentCount,
        long examCount,
        long generatedPaperCount,
        long questionCount,
        long learnerProfileCount,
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
