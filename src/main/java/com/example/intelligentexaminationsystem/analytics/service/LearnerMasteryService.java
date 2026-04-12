package com.example.intelligentexaminationsystem.analytics.service;

import com.example.intelligentexaminationsystem.domain.analytics.LearnerKnowledgeMastery;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class LearnerMasteryService {

    private static final BigDecimal WEAK_THRESHOLD = new BigDecimal("0.60");
    private static final int LOW_SAMPLE_THRESHOLD = 2;

    public List<LearnerKnowledgeMastery> mergeMastery(Long studentId,
                                                      Long lastSessionId,
                                                      LocalDateTime analyzedAt,
                                                      List<AnsweredQuestionContribution> answeredQuestions,
                                                      List<LearnerKnowledgeMastery> existingMasteries) {
        Objects.requireNonNull(studentId, "studentId must not be null");
        Objects.requireNonNull(lastSessionId, "lastSessionId must not be null");
        Objects.requireNonNull(analyzedAt, "analyzedAt must not be null");
        Objects.requireNonNull(answeredQuestions, "answeredQuestions must not be null");
        Objects.requireNonNull(existingMasteries, "existingMasteries must not be null");

        Map<Long, AggregateState> statesByKnowledgeId = new LinkedHashMap<>();
        for (LearnerKnowledgeMastery existingMastery : existingMasteries) {
            statesByKnowledgeId.put(
                    existingMastery.getKnowledgeId(),
                    AggregateState.fromExisting(existingMastery)
            );
        }

        for (AnsweredQuestionContribution answeredQuestion : answeredQuestions) {
            Objects.requireNonNull(answeredQuestion, "answeredQuestion must not be null");
            Objects.requireNonNull(answeredQuestion.questionScore(), "questionScore must not be null");
            Objects.requireNonNull(answeredQuestion.knowledgeMappings(), "knowledgeMappings must not be null");

            for (QuestionKnowledge knowledgeMapping : answeredQuestion.knowledgeMappings()) {
                Objects.requireNonNull(knowledgeMapping, "knowledgeMapping must not be null");
                AggregateState state = statesByKnowledgeId.computeIfAbsent(
                        knowledgeMapping.getKnowledgeId(),
                        ignored -> new AggregateState(studentId, knowledgeMapping.getKnowledgeId())
                );

                BigDecimal contribution = answeredQuestion.questionScore()
                        .multiply(knowledgeMapping.getWeight())
                        .setScale(2, RoundingMode.HALF_UP);

                state.attemptCount += 1;
                state.weightedTotal = state.weightedTotal.add(contribution);
                if (answeredQuestion.correct()) {
                    state.weightedScore = state.weightedScore.add(contribution);
                }
                state.lastSessionId = lastSessionId;
                state.lastAnalyzedAt = analyzedAt;
            }
        }

        List<LearnerKnowledgeMastery> merged = new ArrayList<>();
        for (AggregateState state : statesByKnowledgeId.values()) {
            BigDecimal masteryScore = calculateMasteryScore(state.weightedScore, state.weightedTotal);
            merged.add(LearnerKnowledgeMastery.create(
                    state.studentId,
                    state.knowledgeId,
                    masteryScore,
                    state.attemptCount,
                    state.lastSessionId,
                    state.weightedScore,
                    state.weightedTotal,
                    masteryScore.compareTo(WEAK_THRESHOLD) < 0,
                    state.lastAnalyzedAt
            ));
        }
        return merged;
    }

    public boolean isLowSample(LearnerKnowledgeMastery mastery) {
        Objects.requireNonNull(mastery, "mastery must not be null");
        return mastery.getAttemptCount() < LOW_SAMPLE_THRESHOLD;
    }

    private BigDecimal calculateMasteryScore(BigDecimal weightedScore, BigDecimal weightedTotal) {
        if (weightedTotal.signum() == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return weightedScore.divide(weightedTotal, 2, RoundingMode.HALF_UP);
    }

    public record AnsweredQuestionContribution(
            Long questionId,
            boolean correct,
            BigDecimal questionScore,
            List<QuestionKnowledge> knowledgeMappings
    ) {
    }

    private static final class AggregateState {
        private final Long studentId;
        private final Long knowledgeId;
        private int attemptCount;
        private Long lastSessionId;
        private BigDecimal weightedScore;
        private BigDecimal weightedTotal;
        private LocalDateTime lastAnalyzedAt;

        private AggregateState(Long studentId, Long knowledgeId) {
            this.studentId = studentId;
            this.knowledgeId = knowledgeId;
            this.attemptCount = 0;
            this.weightedScore = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            this.weightedTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        private static AggregateState fromExisting(LearnerKnowledgeMastery mastery) {
            AggregateState state = new AggregateState(mastery.getStudentId(), mastery.getKnowledgeId());
            state.attemptCount = mastery.getAttemptCount();
            state.lastSessionId = mastery.getLastSessionId();
            state.weightedScore = mastery.getWeightedScore();
            state.weightedTotal = mastery.getWeightedTotal();
            state.lastAnalyzedAt = mastery.getLastAnalyzedAt();
            return state;
        }
    }
}
