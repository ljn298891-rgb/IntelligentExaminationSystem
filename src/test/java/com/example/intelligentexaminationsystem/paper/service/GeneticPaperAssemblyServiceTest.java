package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.paper.model.CandidateQuestionView;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.paper.model.PaperChromosome;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GeneticPaperAssemblyServiceTest {

    private final GeneticPaperAssemblyService geneticPaperAssemblyService = new GeneticPaperAssemblyService(
            new FitnessEvaluationService(),
            new AdaptiveProbabilityService());

    @Test
    void shouldGenerateFeasibleChromosomeWithinIterationBudget() {
        PaperAssemblyPlan plan = new PaperAssemblyPlan(
                101L,
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("100.00"),
                100,
                List.of(
                        new PaperAssemblyPlan.RuleRequirement("SINGLE_CHOICE", 10, new BigDecimal("5.00"), List.of(11L, 12L)),
                        new PaperAssemblyPlan.RuleRequirement("MULTI_CHOICE", 10, new BigDecimal("5.00"), List.of(21L, 22L))),
                List.of(
                        candidate(1L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.20"), new BigDecimal("0.58"), 0, List.of(11L, 12L)),
                        candidate(2L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.21"), new BigDecimal("0.59"), 0, List.of(11L, 12L)),
                        candidate(3L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.22"), new BigDecimal("0.60"), 1, List.of(11L, 12L)),
                        candidate(4L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.23"), new BigDecimal("0.61"), 1, List.of(11L, 12L)),
                        candidate(5L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.24"), new BigDecimal("0.60"), 0, List.of(11L, 12L)),
                        candidate(6L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.25"), new BigDecimal("0.59"), 1, List.of(11L, 12L)),
                        candidate(7L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.26"), new BigDecimal("0.60"), 0, List.of(11L, 12L)),
                        candidate(8L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.27"), new BigDecimal("0.61"), 1, List.of(11L, 12L)),
                        candidate(9L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.28"), new BigDecimal("0.60"), 0, List.of(11L, 12L)),
                        candidate(10L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.29"), new BigDecimal("0.59"), 1, List.of(11L, 12L)),
                        candidate(11L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.30"), new BigDecimal("0.58"), 0, List.of(21L, 22L)),
                        candidate(12L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.31"), new BigDecimal("0.59"), 0, List.of(21L, 22L)),
                        candidate(13L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.32"), new BigDecimal("0.60"), 1, List.of(21L, 22L)),
                        candidate(14L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.33"), new BigDecimal("0.61"), 1, List.of(21L, 22L)),
                        candidate(15L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.34"), new BigDecimal("0.60"), 0, List.of(21L, 22L)),
                        candidate(16L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.35"), new BigDecimal("0.59"), 1, List.of(21L, 22L)),
                        candidate(17L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.36"), new BigDecimal("0.60"), 0, List.of(21L, 22L)),
                        candidate(18L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.37"), new BigDecimal("0.61"), 1, List.of(21L, 22L)),
                        candidate(19L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.38"), new BigDecimal("0.60"), 0, List.of(21L, 22L)),
                        candidate(20L, "MULTI_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.39"), new BigDecimal("0.59"), 1, List.of(21L, 22L))));

        PaperChromosome chromosome = geneticPaperAssemblyService.generate(plan);

        assertThat(chromosome.questionIds()).hasSize(20);
        assertThat(chromosome.questionIds()).doesNotHaveDuplicates();
        assertThat(chromosome.fitness()).isNotNull();
        assertThat(chromosome.fitness().totalFitness()).isGreaterThan(new BigDecimal("0.70"));
        assertThat(chromosome.generation()).isLessThanOrEqualTo(80);
    }

    private CandidateQuestionView candidate(Long questionId,
                                            String questionType,
                                            BigDecimal score,
                                            BigDecimal discrimination,
                                            BigDecimal difficulty,
                                            Integer exposureCount,
                                            List<Long> knowledgeIds) {
        return new CandidateQuestionView(questionId, 7L, questionType, score, discrimination, difficulty, exposureCount, knowledgeIds);
    }
}
