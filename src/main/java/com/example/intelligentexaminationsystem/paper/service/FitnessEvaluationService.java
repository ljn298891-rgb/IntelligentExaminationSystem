package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.paper.model.CandidateQuestionView;
import com.example.intelligentexaminationsystem.paper.model.FitnessBreakdown;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.paper.model.PaperChromosome;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FitnessEvaluationService {

    private static final BigDecimal STRUCTURE_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal KNOWLEDGE_WEIGHT = new BigDecimal("0.20");
    private static final BigDecimal DIFFICULTY_WEIGHT = new BigDecimal("0.20");
    private static final BigDecimal DISCRIMINATION_WEIGHT = new BigDecimal("0.10");
    private static final BigDecimal EXPOSURE_WEIGHT = new BigDecimal("0.10");
    private static final BigDecimal SCORE_WEIGHT = new BigDecimal("0.10");
    private static final BigDecimal DURATION_WEIGHT = new BigDecimal("0.05");
    private static final BigDecimal MIN_SCORE = BigDecimal.ZERO;
    private static final BigDecimal MAX_SCORE = BigDecimal.ONE;
    private static final BigDecimal ESTIMATED_MINUTES_PER_QUESTION = new BigDecimal("5");

    public FitnessBreakdown evaluate(PaperChromosome chromosome, PaperAssemblyPlan plan) {
        Map<Long, CandidateQuestionView> candidateById = plan.candidates().stream()
                .collect(Collectors.toMap(CandidateQuestionView::questionId, Function.identity()));
        if (!isValidChromosome(chromosome, candidateById)) {
            return zeroBreakdown();
        }

        List<CandidateQuestionView> selectedQuestions = chromosome.questionIds().stream()
                .map(candidateById::get)
                .toList();

        BigDecimal structureScore = structureScore(selectedQuestions, plan);
        BigDecimal knowledgeScore = knowledgeScore(selectedQuestions, plan);
        BigDecimal difficultyScore = difficultyScore(averageDifficulty(selectedQuestions), plan.targetDifficulty());
        BigDecimal discriminationScore = average(selectedQuestions.stream()
                .map(CandidateQuestionView::discrimination)
                .toList());
        BigDecimal exposureScore = exposureScore(selectedQuestions);
        BigDecimal scoreDistributionScore = scoreDistributionScore(selectedQuestions, plan.totalScore());
        BigDecimal durationScore = durationScore(selectedQuestions.size(), plan.durationMinutes());

        BigDecimal totalFitness = weightedTotal(
                structureScore,
                knowledgeScore,
                difficultyScore,
                discriminationScore,
                exposureScore,
                scoreDistributionScore,
                durationScore);

        return new FitnessBreakdown(
                totalFitness,
                structureScore,
                knowledgeScore,
                difficultyScore,
                discriminationScore,
                exposureScore,
                scoreDistributionScore,
                durationScore);
    }

    public BigDecimal difficultyScore(BigDecimal actualDifficulty, BigDecimal targetDifficulty) {
        BigDecimal difference = actualDifficulty.subtract(targetDifficulty).abs();
        return clamp(MAX_SCORE.subtract(difference));
    }

    private boolean isValidChromosome(PaperChromosome chromosome, Map<Long, CandidateQuestionView> candidateById) {
        if (chromosome.questionIds().isEmpty()) {
            return true;
        }
        if (chromosome.questionIds().stream().anyMatch(java.util.Objects::isNull)) {
            return false;
        }

        Set<Long> uniqueQuestionIds = Set.copyOf(chromosome.questionIds());
        if (uniqueQuestionIds.size() != chromosome.questionIds().size()) {
            return false;
        }
        return candidateById.keySet().containsAll(uniqueQuestionIds);
    }

    private BigDecimal structureScore(List<CandidateQuestionView> selectedQuestions, PaperAssemblyPlan plan) {
        if (plan.rules().isEmpty()) {
            return scale(MAX_SCORE);
        }

        Map<String, Long> selectedByType = selectedQuestions.stream()
                .collect(Collectors.groupingBy(CandidateQuestionView::questionType, Collectors.counting()));

        BigDecimal total = plan.rules().stream()
                .map(rule -> {
                    long selectedCount = selectedByType.getOrDefault(rule.questionType(), 0L);
                    if (rule.questionCount() == null || rule.questionCount() <= 0) {
                        return MAX_SCORE;
                    }
                    return clamp(BigDecimal.valueOf(selectedCount)
                            .divide(BigDecimal.valueOf(rule.questionCount()), 4, RoundingMode.HALF_UP));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return scale(total.divide(BigDecimal.valueOf(plan.rules().size()), 4, RoundingMode.HALF_UP));
    }

    private BigDecimal knowledgeScore(List<CandidateQuestionView> selectedQuestions, PaperAssemblyPlan plan) {
        if (plan.rules().isEmpty()) {
            return scale(MAX_SCORE);
        }

        Map<String, List<CandidateQuestionView>> selectedByType = selectedQuestions.stream()
                .collect(Collectors.groupingBy(CandidateQuestionView::questionType));

        BigDecimal total = plan.rules().stream()
                .map(rule -> {
                    if (rule.requiredKnowledgeIds().isEmpty()) {
                        return MAX_SCORE;
                    }
                    Set<Long> coveredKnowledgeIds = selectedByType.getOrDefault(rule.questionType(), List.of()).stream()
                            .flatMap(candidate -> candidate.knowledgeIds().stream())
                            .collect(Collectors.toSet());
                    long matchedKnowledgeCount = rule.requiredKnowledgeIds().stream()
                            .filter(coveredKnowledgeIds::contains)
                            .count();
                    return clamp(BigDecimal.valueOf(matchedKnowledgeCount)
                            .divide(BigDecimal.valueOf(rule.requiredKnowledgeIds().size()), 4, RoundingMode.HALF_UP));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return scale(total.divide(BigDecimal.valueOf(plan.rules().size()), 4, RoundingMode.HALF_UP));
    }

    private BigDecimal averageDifficulty(List<CandidateQuestionView> selectedQuestions) {
        return average(selectedQuestions.stream().map(CandidateQuestionView::difficulty).toList());
    }

    private BigDecimal exposureScore(List<CandidateQuestionView> selectedQuestions) {
        BigDecimal averageExposure = average(selectedQuestions.stream()
                .map(candidate -> BigDecimal.valueOf(candidate.exposureCount()))
                .toList());
        return scale(BigDecimal.ONE.divide(BigDecimal.ONE.add(averageExposure), 4, RoundingMode.HALF_UP));
    }

    private BigDecimal scoreDistributionScore(List<CandidateQuestionView> selectedQuestions, BigDecimal targetTotalScore) {
        if (targetTotalScore == null || targetTotalScore.compareTo(BigDecimal.ZERO) <= 0) {
            return scale(BigDecimal.ZERO);
        }
        BigDecimal selectedTotalScore = selectedQuestions.stream()
                .map(CandidateQuestionView::score)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal differenceRatio = selectedTotalScore.subtract(targetTotalScore).abs()
                .divide(targetTotalScore, 4, RoundingMode.HALF_UP);
        return clamp(MAX_SCORE.subtract(differenceRatio));
    }

    private BigDecimal durationScore(int selectedQuestionCount, Integer durationMinutes) {
        if (durationMinutes == null || durationMinutes <= 0) {
            return scale(BigDecimal.ZERO);
        }
        BigDecimal estimatedMinutes = BigDecimal.valueOf(selectedQuestionCount).multiply(ESTIMATED_MINUTES_PER_QUESTION);
        BigDecimal differenceRatio = estimatedMinutes.subtract(BigDecimal.valueOf(durationMinutes)).abs()
                .divide(BigDecimal.valueOf(durationMinutes), 4, RoundingMode.HALF_UP);
        return clamp(MAX_SCORE.subtract(differenceRatio));
    }

    private BigDecimal weightedTotal(BigDecimal structureScore,
                                     BigDecimal knowledgeScore,
                                     BigDecimal difficultyScore,
                                     BigDecimal discriminationScore,
                                     BigDecimal exposureScore,
                                     BigDecimal scoreDistributionScore,
                                     BigDecimal durationScore) {
        BigDecimal total = structureScore.multiply(STRUCTURE_WEIGHT)
                .add(knowledgeScore.multiply(KNOWLEDGE_WEIGHT))
                .add(difficultyScore.multiply(DIFFICULTY_WEIGHT))
                .add(discriminationScore.multiply(DISCRIMINATION_WEIGHT))
                .add(exposureScore.multiply(EXPOSURE_WEIGHT))
                .add(scoreDistributionScore.multiply(SCORE_WEIGHT))
                .add(durationScore.multiply(DURATION_WEIGHT));
        return scale(total);
    }

    private BigDecimal average(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(values.size()), 4, RoundingMode.HALF_UP);
    }

    private BigDecimal clamp(BigDecimal value) {
        if (value.compareTo(MIN_SCORE) < 0) {
            return scale(MIN_SCORE);
        }
        if (value.compareTo(MAX_SCORE) > 0) {
            return scale(MAX_SCORE);
        }
        return scale(value);
    }

    private BigDecimal scale(BigDecimal value) {
        return value.setScale(4, RoundingMode.HALF_UP);
    }

    private FitnessBreakdown zeroBreakdown() {
        return new FitnessBreakdown(
                scale(BigDecimal.ZERO),
                scale(BigDecimal.ZERO),
                scale(BigDecimal.ZERO),
                scale(BigDecimal.ZERO),
                scale(BigDecimal.ZERO),
                scale(BigDecimal.ZERO),
                scale(BigDecimal.ZERO),
                scale(BigDecimal.ZERO));
    }
}
