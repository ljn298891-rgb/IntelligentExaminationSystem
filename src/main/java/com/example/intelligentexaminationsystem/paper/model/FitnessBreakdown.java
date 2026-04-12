package com.example.intelligentexaminationsystem.paper.model;

import java.math.BigDecimal;

public record FitnessBreakdown(
        BigDecimal totalFitness,
        BigDecimal structureScore,
        BigDecimal knowledgeScore,
        BigDecimal difficultyScore,
        BigDecimal discriminationScore,
        BigDecimal exposureScore,
        BigDecimal scoreDistributionScore,
        BigDecimal durationScore
) {
}
