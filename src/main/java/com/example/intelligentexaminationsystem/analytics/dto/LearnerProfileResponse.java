package com.example.intelligentexaminationsystem.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LearnerProfileResponse(
        Long studentId,
        Integer totalExamCount,
        BigDecimal avgScore,
        BigDecimal latestScore,
        BigDecimal overallMastery,
        Integer weakKnowledgeCount,
        LocalDateTime lastAnalyzedAt
) {
}
