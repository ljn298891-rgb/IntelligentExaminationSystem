package com.example.intelligentexaminationsystem.analytics.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LearnerAnalysisSnapshotResponse(
        Long snapshotId,
        BigDecimal totalScore,
        BigDecimal overallMastery,
        Integer weakKnowledgeCount,
        LocalDateTime generatedAt
) {
}
