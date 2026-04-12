package com.example.intelligentexaminationsystem.analytics.recommendation;

import com.example.intelligentexaminationsystem.domain.analytics.LearnerKnowledgeMastery;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AdaptiveDifficultyRecommendationStrategyTest {

    private final RecommendationStrategy recommendationStrategy = new AdaptiveDifficultyRecommendationStrategy();

    @Test
    void shouldPreferLowThenMediumDifficultyForVeryWeakKnowledgeAndExcludeLatestExamQuestions() {
        LearnerKnowledgeMastery mastery = mastery(101L, "0.35", 3);

        RecommendationStrategy.RecommendationGroup result = recommendationStrategy.recommend(
                new RecommendationStrategy.KnowledgeRecommendationRequest(
                        mastery,
                        List.of(
                                candidate(1001L, "LOW", false, false),
                                candidate(1002L, "MEDIUM", false, false),
                                candidate(1003L, "LOW", true, false),
                                candidate(1004L, "HIGH", false, false)
                        ),
                        3
                )
        );

        assertThat(result.knowledgeId()).isEqualTo(101L);
        assertThat(result.strategyCode()).isEqualTo("adaptive-difficulty");
        assertThat(result.strategyVersion()).isEqualTo("v1");
        assertThat(result.targetMasteryBand()).isEqualTo("LT_0_40");
        assertThat(result.difficultyPolicy()).isEqualTo("LOW_THEN_MEDIUM");
        assertThat(result.questionIds()).containsExactly(1001L, 1002L, 1004L);
    }

    @Test
    void shouldPreferMediumThenLowDifficultyForBorderlineWeakKnowledge() {
        LearnerKnowledgeMastery mastery = mastery(102L, "0.55", 3);

        RecommendationStrategy.RecommendationGroup result = recommendationStrategy.recommend(
                new RecommendationStrategy.KnowledgeRecommendationRequest(
                        mastery,
                        List.of(
                                candidate(2001L, "LOW", false, false),
                                candidate(2002L, "MEDIUM", false, false),
                                candidate(2003L, "HIGH", false, false)
                        ),
                        3
                )
        );

        assertThat(result.targetMasteryBand()).isEqualTo("0_40_TO_0_59");
        assertThat(result.difficultyPolicy()).isEqualTo("MEDIUM_THEN_LOW");
        assertThat(result.questionIds()).containsExactly(2002L, 2001L, 2003L);
    }

    @Test
    void shouldPreferUnseenQuestionsBeforePreviouslyAnsweredOnes() {
        LearnerKnowledgeMastery mastery = mastery(103L, "0.45", 3);

        RecommendationStrategy.RecommendationGroup result = recommendationStrategy.recommend(
                new RecommendationStrategy.KnowledgeRecommendationRequest(
                        mastery,
                        List.of(
                                candidate(3001L, "MEDIUM", false, true),
                                candidate(3002L, "MEDIUM", false, false),
                                candidate(3003L, "LOW", false, false)
                        ),
                        3
                )
        );

        assertThat(result.questionIds()).containsExactly(3002L, 3003L, 3001L);
    }

    @Test
    void shouldFallbackToPreviouslyAnsweredQuestionsWhenUnseenQuestionsAreInsufficient() {
        LearnerKnowledgeMastery mastery = mastery(104L, "0.38", 3);

        RecommendationStrategy.RecommendationGroup result = recommendationStrategy.recommend(
                new RecommendationStrategy.KnowledgeRecommendationRequest(
                        mastery,
                        List.of(
                                candidate(4001L, "LOW", false, false),
                                candidate(4002L, "MEDIUM", false, true),
                                candidate(4003L, "LOW", false, true)
                        ),
                        3
                )
        );

        assertThat(result.questionIds()).containsExactly(4001L, 4003L, 4002L);
    }

    private LearnerKnowledgeMastery mastery(Long knowledgeId, String masteryScore, int attemptCount) {
        return LearnerKnowledgeMastery.create(
                7L,
                knowledgeId,
                new BigDecimal(masteryScore),
                attemptCount,
                301L,
                BigDecimal.ONE,
                BigDecimal.ONE,
                new BigDecimal(masteryScore).compareTo(new BigDecimal("0.60")) < 0,
                LocalDateTime.parse("2026-04-21T10:30:00")
        );
    }

    private RecommendationStrategy.QuestionCandidate candidate(Long questionId,
                                                               String difficulty,
                                                               boolean appearedInLatestExam,
                                                               boolean answeredBefore) {
        return new RecommendationStrategy.QuestionCandidate(questionId, difficulty, appearedInLatestExam, answeredBefore);
    }
}
