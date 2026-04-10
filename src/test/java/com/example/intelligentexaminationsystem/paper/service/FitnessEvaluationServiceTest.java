package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.paper.model.CandidateQuestionView;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.paper.model.PaperChromosome;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class FitnessEvaluationServiceTest {

    private final FitnessEvaluationService fitnessEvaluationService = new FitnessEvaluationService();

    @Test
    void shouldScoreCloserDifficultyMatchHigherThanFartherMatch() {
        BigDecimal closeScore = fitnessEvaluationService.difficultyScore(new BigDecimal("0.58"), new BigDecimal("0.60"));
        BigDecimal farScore = fitnessEvaluationService.difficultyScore(new BigDecimal("0.25"), new BigDecimal("0.60"));

        assertThat(closeScore).isGreaterThan(farScore);
    }

    @Test
    void shouldCalculateWeightedFitnessBreakdown() {
        CandidateQuestionView first = new CandidateQuestionView(
                1L,
                7L,
                "SINGLE_CHOICE",
                new BigDecimal("5.00"),
                new BigDecimal("0.20"),
                new BigDecimal("0.58"),
                0,
                List.of(11L, 12L));
        CandidateQuestionView second = new CandidateQuestionView(
                2L,
                7L,
                "SINGLE_CHOICE",
                new BigDecimal("5.00"),
                new BigDecimal("0.40"),
                new BigDecimal("0.62"),
                1,
                List.of(11L));

        PaperAssemblyPlan plan = new PaperAssemblyPlan(
                101L,
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("10.00"),
                10,
                List.of(new PaperAssemblyPlan.RuleRequirement(
                        "SINGLE_CHOICE",
                        2,
                        new BigDecimal("5.00"),
                        List.of(11L, 12L))),
                List.of(first, second));

        PaperChromosome chromosome = new PaperChromosome(List.of(1L, 2L), null, 0, false);

        var breakdown = fitnessEvaluationService.evaluate(chromosome, plan);

        assertThat(breakdown.structureScore()).isEqualByComparingTo("1.0000");
        assertThat(breakdown.knowledgeScore()).isEqualByComparingTo("1.0000");
        assertThat(breakdown.difficultyScore()).isEqualByComparingTo("1.0000");
        assertThat(breakdown.discriminationScore()).isEqualByComparingTo("0.3000");
        assertThat(breakdown.exposureScore()).isEqualByComparingTo("0.6667");
        assertThat(breakdown.scoreDistributionScore()).isEqualByComparingTo("1.0000");
        assertThat(breakdown.durationScore()).isEqualByComparingTo("1.0000");
        assertThat(breakdown.totalFitness()).isEqualByComparingTo("0.8967");
    }

    @Test
    void shouldReturnZeroFitnessForDuplicateOrUnknownGenes() {
        CandidateQuestionView first = new CandidateQuestionView(
                1L,
                7L,
                "SINGLE_CHOICE",
                new BigDecimal("5.00"),
                new BigDecimal("0.20"),
                new BigDecimal("0.58"),
                0,
                List.of(11L, 12L));

        PaperAssemblyPlan plan = new PaperAssemblyPlan(
                101L,
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("10.00"),
                10,
                List.of(new PaperAssemblyPlan.RuleRequirement(
                        "SINGLE_CHOICE",
                        1,
                        new BigDecimal("5.00"),
                        List.of(11L, 12L))),
                List.of(first));

        PaperChromosome invalidChromosome = new PaperChromosome(List.of(1L, 1L, 999L), null, 0, false);

        var breakdown = fitnessEvaluationService.evaluate(invalidChromosome, plan);

        assertThat(breakdown.totalFitness()).isEqualByComparingTo("0.0000");
        assertThat(breakdown.structureScore()).isEqualByComparingTo("0.0000");
        assertThat(breakdown.knowledgeScore()).isEqualByComparingTo("0.0000");
        assertThat(breakdown.difficultyScore()).isEqualByComparingTo("0.0000");
        assertThat(breakdown.discriminationScore()).isEqualByComparingTo("0.0000");
        assertThat(breakdown.exposureScore()).isEqualByComparingTo("0.0000");
        assertThat(breakdown.scoreDistributionScore()).isEqualByComparingTo("0.0000");
        assertThat(breakdown.durationScore()).isEqualByComparingTo("0.0000");
    }

    @Test
    void shouldNotDivideByZeroForZeroTargetScoreOrDuration() {
        CandidateQuestionView first = new CandidateQuestionView(
                1L,
                7L,
                "SINGLE_CHOICE",
                new BigDecimal("5.00"),
                new BigDecimal("0.20"),
                new BigDecimal("0.58"),
                0,
                List.of(11L, 12L));

        PaperAssemblyPlan plan = new PaperAssemblyPlan(
                101L,
                7L,
                new BigDecimal("0.60"),
                BigDecimal.ZERO,
                0,
                List.of(new PaperAssemblyPlan.RuleRequirement(
                        "SINGLE_CHOICE",
                        1,
                        new BigDecimal("5.00"),
                        List.of(11L, 12L))),
                List.of(first));

        PaperChromosome chromosome = new PaperChromosome(List.of(1L), null, 0, false);

        assertThatCode(() -> {
            var breakdown = fitnessEvaluationService.evaluate(chromosome, plan);
            assertThat(breakdown.scoreDistributionScore()).isEqualByComparingTo("0.0000");
            assertThat(breakdown.durationScore()).isEqualByComparingTo("0.0000");
        }).doesNotThrowAnyException();
    }
}
