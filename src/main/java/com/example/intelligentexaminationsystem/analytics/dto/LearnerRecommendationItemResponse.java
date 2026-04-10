package com.example.intelligentexaminationsystem.analytics.dto;

import java.util.List;

public record LearnerRecommendationItemResponse(
        Long knowledgeId,
        String recommendationType,
        String status,
        String reasonText,
        String strategyCode,
        String strategyVersion,
        String targetMasteryBand,
        String difficultyPolicy,
        List<Long> questionIds
) {
}
