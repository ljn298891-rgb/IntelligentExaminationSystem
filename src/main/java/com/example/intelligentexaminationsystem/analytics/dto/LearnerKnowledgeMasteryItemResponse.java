package com.example.intelligentexaminationsystem.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LearnerKnowledgeMasteryItemResponse(
        Long knowledgeId,
        String knowledgeName,
        Integer attemptCount,
        BigDecimal masteryScore,
        Boolean weak,
        LocalDateTime lastAnalyzedAt
) {
}
