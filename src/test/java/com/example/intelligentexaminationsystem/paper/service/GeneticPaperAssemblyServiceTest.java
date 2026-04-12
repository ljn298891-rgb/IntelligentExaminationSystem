package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.paper.model.CandidateQuestionView;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.paper.model.PaperChromosome;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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

    @Test
    void shouldRespectSameTypeRulesSeparately() {
        PaperAssemblyPlan plan = new PaperAssemblyPlan(
                202L,
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("10.00"),
                10,
                List.of(
                        new PaperAssemblyPlan.RuleRequirement("SINGLE_CHOICE", 1, new BigDecimal("5.00"), List.of(11L)),
                        new PaperAssemblyPlan.RuleRequirement("SINGLE_CHOICE", 1, new BigDecimal("5.00"), List.of(22L))),
                List.of(
                        candidate(1L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.20"), new BigDecimal("0.58"), 0, List.of(11L)),
                        candidate(2L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.21"), new BigDecimal("0.59"), 0, List.of(22L)),
                        candidate(3L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.22"), new BigDecimal("0.60"), 0, List.of(11L, 22L)),
                        candidate(4L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.23"), new BigDecimal("0.61"), 0, List.of(11L, 22L))));

        PaperChromosome chromosome = geneticPaperAssemblyService.generate(plan);

        assertThat(chromosome.questionIds()).hasSize(2);
        assertThat(chromosome.questionIds()).doesNotHaveDuplicates();

        Map<Long, CandidateQuestionView> candidateById = plan.candidates().stream()
                .collect(Collectors.toMap(CandidateQuestionView::questionId, candidate -> candidate));
        assertThat(candidateById.get(chromosome.questionIds().get(0)).knowledgeIds()).contains(11L);
        assertThat(candidateById.get(chromosome.questionIds().get(1)).knowledgeIds()).contains(22L);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldInitializePopulationWithRealDiversity() throws Exception {
        PaperAssemblyPlan plan = new PaperAssemblyPlan(
                303L,
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("20.00"),
                20,
                List.of(
                        new PaperAssemblyPlan.RuleRequirement("SINGLE_CHOICE", 2, new BigDecimal("5.00"), List.of(11L))),
                List.of(
                        candidate(1L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.20"), new BigDecimal("0.58"), 0, List.of(11L)),
                        candidate(2L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.21"), new BigDecimal("0.59"), 1, List.of(11L)),
                        candidate(3L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.22"), new BigDecimal("0.60"), 2, List.of(11L)),
                        candidate(4L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.23"), new BigDecimal("0.61"), 3, List.of(11L)),
                        candidate(5L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.24"), new BigDecimal("0.62"), 4, List.of(11L)),
                        candidate(6L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.25"), new BigDecimal("0.63"), 5, List.of(11L))));

        Method initializePopulation = GeneticPaperAssemblyService.class
                .getDeclaredMethod("initializePopulation", PaperAssemblyPlan.class, java.util.Random.class, int.class);
        initializePopulation.setAccessible(true);

        List<PaperChromosome> population = (List<PaperChromosome>) initializePopulation.invoke(
                geneticPaperAssemblyService,
                plan,
                new java.util.Random(1234L),
                4);

        Set<List<Long>> distinctChromosomes = population.stream()
                .map(PaperChromosome::questionIds)
                .collect(Collectors.toSet());

        assertThat(distinctChromosomes.size()).isGreaterThan(1);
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
