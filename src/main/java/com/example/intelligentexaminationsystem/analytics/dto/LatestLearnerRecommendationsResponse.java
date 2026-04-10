package com.example.intelligentexaminationsystem.analytics.dto;

import java.util.List;

public record LatestLearnerRecommendationsResponse(
        Long snapshotId,
        List<LearnerRecommendationItemResponse> recommendations
) {
}
