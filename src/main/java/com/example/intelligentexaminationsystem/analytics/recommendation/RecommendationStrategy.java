package com.example.intelligentexaminationsystem.analytics.recommendation;

import com.example.intelligentexaminationsystem.domain.analytics.LearnerKnowledgeMastery;

import java.util.List;

public interface RecommendationStrategy {

    RecommendationGroup recommend(KnowledgeRecommendationRequest request);

    record KnowledgeRecommendationRequest(
            LearnerKnowledgeMastery mastery,
            List<QuestionCandidate> candidates,
            int limit
    ) {
    }

    record QuestionCandidate(
            Long questionId,
            String difficulty,
            boolean appearedInLatestExam,
            boolean answeredBefore
    ) {
    }

    record RecommendationGroup(
            Long knowledgeId,
            String strategyCode,
            String strategyVersion,
            String targetMasteryBand,
            String difficultyPolicy,
            List<Long> questionIds
    ) {
    }
}
