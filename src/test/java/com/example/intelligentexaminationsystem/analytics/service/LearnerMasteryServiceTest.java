package com.example.intelligentexaminationsystem.analytics.service;

import com.example.intelligentexaminationsystem.domain.analytics.LearnerKnowledgeMastery;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class LearnerMasteryServiceTest {

    private final LearnerMasteryService learnerMasteryService = new LearnerMasteryService();

    @Test
    void shouldAggregateWeightedMasteryAndMarkWeakKnowledgePoints() {
        List<LearnerMasteryService.AnsweredQuestionContribution> answeredQuestions = List.of(
                new LearnerMasteryService.AnsweredQuestionContribution(
                        9001L,
                        true,
                        BigDecimal.valueOf(10),
                        List.of(
                                QuestionKnowledge.create(9001L, 101L, BigDecimal.valueOf(0.60)),
                                QuestionKnowledge.create(9001L, 102L, BigDecimal.valueOf(0.40))
                        )
                ),
                new LearnerMasteryService.AnsweredQuestionContribution(
                        9002L,
                        false,
                        BigDecimal.valueOf(5),
                        List.of(QuestionKnowledge.create(9002L, 101L, BigDecimal.ONE))
                )
        );

        List<LearnerKnowledgeMastery> result = learnerMasteryService.mergeMastery(
                7L,
                301L,
                LocalDateTime.parse("2026-04-21T10:30:00"),
                answeredQuestions,
                List.of()
        );

        Map<Long, LearnerKnowledgeMastery> byKnowledgeId = result.stream()
                .collect(Collectors.toMap(LearnerKnowledgeMastery::getKnowledgeId, Function.identity()));

        assertThat(byKnowledgeId).hasSize(2);

        LearnerKnowledgeMastery databaseMastery = byKnowledgeId.get(101L);
        assertThat(databaseMastery.getStudentId()).isEqualTo(7L);
        assertThat(databaseMastery.getAttemptCount()).isEqualTo(2);
        assertThat(databaseMastery.getLastSessionId()).isEqualTo(301L);
        assertThat(databaseMastery.getWeightedScore()).isEqualByComparingTo("6.00");
        assertThat(databaseMastery.getWeightedTotal()).isEqualByComparingTo("11.00");
        assertThat(databaseMastery.getMasteryScore()).isEqualByComparingTo("0.55");
        assertThat(databaseMastery.getWeak()).isTrue();

        LearnerKnowledgeMastery transactionMastery = byKnowledgeId.get(102L);
        assertThat(transactionMastery.getAttemptCount()).isEqualTo(1);
        assertThat(transactionMastery.getWeightedScore()).isEqualByComparingTo("4.00");
        assertThat(transactionMastery.getWeightedTotal()).isEqualByComparingTo("4.00");
        assertThat(transactionMastery.getMasteryScore()).isEqualByComparingTo("1.00");
        assertThat(transactionMastery.getWeak()).isFalse();
        assertThat(learnerMasteryService.isLowSample(transactionMastery)).isTrue();
    }

    @Test
    void shouldMergeNewSubmissionIntoExistingMasteryState() {
        LearnerKnowledgeMastery existingMastery = LearnerKnowledgeMastery.create(
                7L,
                101L,
                new BigDecimal("0.30"),
                2,
                201L,
                new BigDecimal("3.00"),
                new BigDecimal("10.00"),
                true,
                LocalDateTime.parse("2026-04-01T09:00:00")
        );

        List<LearnerKnowledgeMastery> result = learnerMasteryService.mergeMastery(
                7L,
                301L,
                LocalDateTime.parse("2026-04-21T10:30:00"),
                List.of(
                        new LearnerMasteryService.AnsweredQuestionContribution(
                                9003L,
                                true,
                                BigDecimal.valueOf(10),
                                List.of(QuestionKnowledge.create(9003L, 101L, BigDecimal.valueOf(0.50)))
                        )
                ),
                List.of(existingMastery)
        );

        assertThat(result).hasSize(1);
        LearnerKnowledgeMastery merged = result.get(0);
        assertThat(merged.getAttemptCount()).isEqualTo(3);
        assertThat(merged.getLastSessionId()).isEqualTo(301L);
        assertThat(merged.getWeightedScore()).isEqualByComparingTo("8.00");
        assertThat(merged.getWeightedTotal()).isEqualByComparingTo("15.00");
        assertThat(merged.getMasteryScore()).isEqualByComparingTo("0.53");
        assertThat(merged.getWeak()).isTrue();
        assertThat(merged.getLastAnalyzedAt()).isEqualTo(LocalDateTime.parse("2026-04-21T10:30:00"));
    }

    @Test
    void shouldNotMarkKnowledgeWeakWhenMasteryScoreIsExactlyThreshold() {
        List<LearnerKnowledgeMastery> result = learnerMasteryService.mergeMastery(
                7L,
                301L,
                LocalDateTime.parse("2026-04-21T10:30:00"),
                List.of(
                        new LearnerMasteryService.AnsweredQuestionContribution(
                                9004L,
                                true,
                                BigDecimal.valueOf(3),
                                List.of(QuestionKnowledge.create(9004L, 103L, BigDecimal.ONE))
                        ),
                        new LearnerMasteryService.AnsweredQuestionContribution(
                                9005L,
                                false,
                                BigDecimal.valueOf(2),
                                List.of(QuestionKnowledge.create(9005L, 103L, BigDecimal.ONE))
                        )
                ),
                List.of()
        );

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMasteryScore()).isEqualByComparingTo("0.60");
        assertThat(result.get(0).getWeak()).isFalse();
    }

    @Test
    void shouldRecognizeLowSampleOnlyWhenAttemptCountIsLessThanTwo() {
        LearnerKnowledgeMastery lowSample = LearnerKnowledgeMastery.create(
                7L,
                101L,
                new BigDecimal("1.00"),
                1,
                301L,
                new BigDecimal("4.00"),
                new BigDecimal("4.00"),
                false,
                LocalDateTime.parse("2026-04-21T10:30:00")
        );
        LearnerKnowledgeMastery regularSample = LearnerKnowledgeMastery.create(
                7L,
                102L,
                new BigDecimal("0.75"),
                2,
                301L,
                new BigDecimal("6.00"),
                new BigDecimal("8.00"),
                false,
                LocalDateTime.parse("2026-04-21T10:30:00")
        );

        assertThat(learnerMasteryService.isLowSample(lowSample)).isTrue();
        assertThat(learnerMasteryService.isLowSample(regularSample)).isFalse();
    }
}
