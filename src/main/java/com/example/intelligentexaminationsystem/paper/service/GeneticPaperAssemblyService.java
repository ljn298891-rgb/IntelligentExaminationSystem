package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.paper.model.CandidateQuestionView;
import com.example.intelligentexaminationsystem.paper.model.FitnessBreakdown;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan.RuleRequirement;
import com.example.intelligentexaminationsystem.paper.model.PaperChromosome;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GeneticPaperAssemblyService {

    private static final int POPULATION_SIZE = 24;
    private static final int MAX_GENERATIONS = 80;
    private static final int ELITE_COUNT = 2;
    private static final BigDecimal TARGET_FITNESS = new BigDecimal("0.85");

    private final FitnessEvaluationService fitnessEvaluationService;
    private final AdaptiveProbabilityService adaptiveProbabilityService;

    public GeneticPaperAssemblyService(FitnessEvaluationService fitnessEvaluationService,
                                       AdaptiveProbabilityService adaptiveProbabilityService) {
        this.fitnessEvaluationService = fitnessEvaluationService;
        this.adaptiveProbabilityService = adaptiveProbabilityService;
    }

    public PaperChromosome generate(PaperAssemblyPlan plan) {
        return generate(plan, GenerationParameters.defaultParameters());
    }

    public PaperChromosome generate(PaperAssemblyPlan plan, GenerationParameters parameters) {
        if (plan.candidates().isEmpty() || plan.rules().isEmpty()) {
            FitnessBreakdown zeroFitness = zeroFitness();
            return new PaperChromosome(List.of(), zeroFitness, 0, false);
        }

        GenerationParameters effectiveParameters = GenerationParameters.normalize(parameters);
        Random random = new Random(seedFor(plan));
        Map<Long, CandidateQuestionView> candidateById = plan.candidates().stream()
                .collect(Collectors.toMap(CandidateQuestionView::questionId, Function.identity()));

        List<PaperChromosome> population = initializePopulation(plan, random, effectiveParameters.populationSize());
        PaperChromosome best = evaluateBest(population);

        int generation = 0;
        while (generation < effectiveParameters.maxGenerations() && best.fitness().totalFitness().compareTo(TARGET_FITNESS) < 0) {
            BigDecimal populationAverage = averageFitness(population);
            List<PaperChromosome> nextPopulation = new ArrayList<>();
            nextPopulation.addAll(elites(population));

            while (nextPopulation.size() < effectiveParameters.populationSize()) {
                PaperChromosome parentA = tournamentSelect(population, random);
                PaperChromosome parentB = tournamentSelect(population, random);
                BigDecimal crossoverRate = adaptiveProbabilityService.crossoverRate(
                        parentA.fitness().totalFitness(),
                        populationAverage);

                PaperChromosome child = random.nextDouble() < crossoverRate.doubleValue()
                        ? crossover(parentA, parentB, plan, random)
                        : cloneChromosome(parentA);

                BigDecimal mutationRate = adaptiveProbabilityService.mutationRate(
                        child.fitness() == null ? BigDecimal.ZERO : child.fitness().totalFitness(),
                        populationAverage);
                child = mutate(child, plan, mutationRate, random);
                child = repair(child, plan, candidateById);
                child = evaluate(child, plan);
                nextPopulation.add(child);
            }

            population = nextPopulation;
            PaperChromosome currentBest = evaluateBest(population);
            if (currentBest.fitness().totalFitness().compareTo(best.fitness().totalFitness()) > 0) {
                best = currentBest;
            }
            generation++;
        }

        return new PaperChromosome(best.questionIds(), best.fitness(), generation, best.repaired());
    }

    private List<PaperChromosome> initializePopulation(PaperAssemblyPlan plan, Random random, int populationSize) {
        List<PaperChromosome> population = new ArrayList<>();
        Map<Long, CandidateQuestionView> candidateById = candidateIndex(plan);
        PaperChromosome seed = evaluate(repair(seedChromosome(plan, random, true), plan, candidateById), plan);
        population.add(seed);
        while (population.size() < populationSize) {
            PaperChromosome chromosome = seedChromosome(plan, random, false);
            chromosome = repair(chromosome, plan, candidateById);
            chromosome = evaluate(chromosome, plan);
            population.add(chromosome);
        }
        return population;
    }

    private PaperChromosome seedChromosome(PaperAssemblyPlan plan, Random random, boolean greedy) {
        List<Long> questionIds = new ArrayList<>();
        Set<Long> selectedQuestionIds = new HashSet<>();
        for (RuleRequirement rule : plan.rules()) {
            for (int index = 0; index < safeCount(rule.questionCount()); index++) {
                List<CandidateQuestionView> candidatesForRule = eligibleCandidatesForRule(plan, rule, selectedQuestionIds);
                if (candidatesForRule.isEmpty()) {
                    continue;
                }
                CandidateQuestionView chosen = greedy
                        ? candidatesForRule.stream()
                        .sorted(Comparator.comparingDouble(candidate -> -heuristicScore(candidate, plan)))
                        .findFirst()
                        .orElse(candidatesForRule.get(0))
                        : pickRandomCandidate(candidatesForRule, plan, random);
                questionIds.add(chosen.questionId());
                selectedQuestionIds.add(chosen.questionId());
            }
        }
        return new PaperChromosome(questionIds, null, 0, false);
    }

    private PaperChromosome crossover(PaperChromosome parentA, PaperChromosome parentB, PaperAssemblyPlan plan, Random random) {
        List<Long> combined = new ArrayList<>();
        Set<Long> questionIds = new LinkedHashSet<>();
        List<Long> parentAIds = parentA.questionIds();
        List<Long> parentBIds = parentB.questionIds();
        int splitA = parentAIds.isEmpty() ? 0 : random.nextInt(parentAIds.size());
        int splitB = parentBIds.isEmpty() ? 0 : random.nextInt(parentBIds.size());
        questionIds.addAll(parentAIds.subList(0, splitA));
        questionIds.addAll(parentBIds.subList(splitB, parentBIds.size()));
        combined.addAll(questionIds);
        return new PaperChromosome(combined, null, Math.max(parentA.generation(), parentB.generation()) + 1, true);
    }

    private PaperChromosome mutate(PaperChromosome chromosome, PaperAssemblyPlan plan, BigDecimal mutationRate, Random random) {
        if (chromosome.questionIds().isEmpty() || random.nextDouble() >= mutationRate.doubleValue()) {
            return chromosome;
        }

        List<Long> mutatedQuestionIds = new ArrayList<>(chromosome.questionIds());
        int mutationCount = Math.max(1, (int) Math.round(mutationRate.doubleValue() * 3));
        for (int index = 0; index < mutationCount; index++) {
            if (mutatedQuestionIds.isEmpty()) {
                break;
            }
            int replaceIndex = random.nextInt(mutatedQuestionIds.size());
            RuleRequirement rule = ruleForPosition(plan, replaceIndex);
            Set<Long> selectedQuestionIds = new HashSet<>(mutatedQuestionIds);
            selectedQuestionIds.remove(mutatedQuestionIds.get(replaceIndex));
            List<CandidateQuestionView> alternatives = eligibleCandidatesForRule(plan, rule, selectedQuestionIds)
                    .stream()
                    .sorted(Comparator.comparingDouble(candidate -> -heuristicScore(candidate, plan)))
                    .toList();
            if (!alternatives.isEmpty()) {
                mutatedQuestionIds.set(replaceIndex, alternatives.get(0).questionId());
            }
        }
        return new PaperChromosome(mutatedQuestionIds, null, chromosome.generation() + 1, true);
    }

    private PaperChromosome repair(PaperChromosome chromosome,
                                   PaperAssemblyPlan plan,
                                   Map<Long, CandidateQuestionView> candidateById) {
        List<Long> sourceQuestionIds = new ArrayList<>(chromosome.questionIds());
        List<Long> repairedQuestionIds = new ArrayList<>();
        Set<Long> selectedQuestionIds = new LinkedHashSet<>();
        int sourceIndex = 0;

        for (RuleRequirement rule : plan.rules()) {
            for (int slot = 0; slot < safeCount(rule.questionCount()); slot++) {
                Long selectedQuestionId = sourceIndex < sourceQuestionIds.size() ? sourceQuestionIds.get(sourceIndex) : null;
                sourceIndex++;

                if (selectedQuestionId != null) {
                    CandidateQuestionView candidate = candidateById.get(selectedQuestionId);
                    boolean eligible = candidate != null
                            && isEligibleForRule(candidate, rule)
                            && !selectedQuestionIds.contains(selectedQuestionId);
                    if (eligible) {
                        repairedQuestionIds.add(selectedQuestionId);
                        selectedQuestionIds.add(selectedQuestionId);
                        continue;
                    }
                }

                List<CandidateQuestionView> fillCandidates = eligibleCandidatesForRule(plan, rule, selectedQuestionIds);
                if (!fillCandidates.isEmpty()) {
                    CandidateQuestionView replacement = fillCandidates.stream()
                            .sorted(Comparator.comparingDouble(candidate -> -heuristicScore(candidate, plan)))
                            .findFirst()
                            .orElse(fillCandidates.get(0));
                    repairedQuestionIds.add(replacement.questionId());
                    selectedQuestionIds.add(replacement.questionId());
                }
            }
        }

        return new PaperChromosome(repairedQuestionIds, null, chromosome.generation(), true);
    }

    private PaperChromosome evaluate(PaperChromosome chromosome, PaperAssemblyPlan plan) {
        FitnessBreakdown fitness = fitnessEvaluationService.evaluate(chromosome, plan);
        return new PaperChromosome(chromosome.questionIds(), fitness, chromosome.generation(), chromosome.repaired());
    }

    private PaperChromosome cloneChromosome(PaperChromosome chromosome) {
        return new PaperChromosome(new ArrayList<>(chromosome.questionIds()), chromosome.fitness(), chromosome.generation(), chromosome.repaired());
    }

    private List<PaperChromosome> elites(List<PaperChromosome> population) {
        return population.stream()
                .sorted(Comparator.comparing((PaperChromosome chromosome) -> chromosome.fitness().totalFitness()).reversed())
                .limit(ELITE_COUNT)
                .map(this::cloneChromosome)
                .map(chromosome -> new PaperChromosome(chromosome.questionIds(), chromosome.fitness(), chromosome.generation(), chromosome.repaired()))
                .toList();
    }

    private PaperChromosome tournamentSelect(List<PaperChromosome> population, Random random) {
        PaperChromosome best = null;
        for (int index = 0; index < 3; index++) {
            PaperChromosome contender = population.get(random.nextInt(population.size()));
            if (best == null || contender.fitness().totalFitness().compareTo(best.fitness().totalFitness()) > 0) {
                best = contender;
            }
        }
        return best;
    }

    private PaperChromosome evaluateBest(List<PaperChromosome> population) {
        return population.stream()
                .sorted(Comparator.comparing((PaperChromosome chromosome) -> chromosome.fitness().totalFitness()).reversed())
                .findFirst()
                .orElseGet(() -> new PaperChromosome(List.of(), zeroFitness(), 0, false));
    }

    private BigDecimal averageFitness(List<PaperChromosome> population) {
        if (population.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = population.stream()
                .map(chromosome -> chromosome.fitness().totalFitness())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(population.size()), 4, RoundingMode.HALF_UP);
    }

    private Map<Long, CandidateQuestionView> candidateIndex(PaperAssemblyPlan plan) {
        return plan.candidates().stream()
                .collect(Collectors.toMap(CandidateQuestionView::questionId, Function.identity()));
    }

    private List<CandidateQuestionView> candidatesForRule(PaperAssemblyPlan plan, RuleRequirement rule) {
        return plan.candidates().stream()
                .filter(candidate -> isEligibleForRule(candidate, rule))
                .toList();
    }

    private List<CandidateQuestionView> eligibleCandidatesForRule(PaperAssemblyPlan plan,
                                                                  RuleRequirement rule,
                                                                  Set<Long> excludedQuestionIds) {
        return plan.candidates().stream()
                .filter(candidate -> isEligibleForRule(candidate, rule))
                .filter(candidate -> !excludedQuestionIds.contains(candidate.questionId()))
                .toList();
    }

    private boolean isEligibleForRule(CandidateQuestionView candidate, RuleRequirement rule) {
        if (!rule.questionType().equals(candidate.questionType())) {
            return false;
        }
        if (candidate.score() == null || rule.scorePerQuestion() == null) {
            return false;
        }
        if (candidate.score().compareTo(rule.scorePerQuestion()) != 0) {
            return false;
        }
        Set<Long> candidateKnowledgeIds = candidate.knowledgeIds() == null
                ? Set.of()
                : Set.copyOf(candidate.knowledgeIds());
        return candidateKnowledgeIds.containsAll(rule.requiredKnowledgeIds());
    }

    private RuleRequirement ruleForPosition(PaperAssemblyPlan plan, int questionIndex) {
        int currentIndex = 0;
        for (RuleRequirement rule : plan.rules()) {
            int count = safeCount(rule.questionCount());
            if (questionIndex >= currentIndex && questionIndex < currentIndex + count) {
                return rule;
            }
            currentIndex += count;
        }
        return plan.rules().get(plan.rules().size() - 1);
    }

    private double heuristicScore(CandidateQuestionView candidate, PaperAssemblyPlan plan) {
        double difficultyCloseness = fitnessEvaluationService
                .difficultyScore(candidate.difficulty(), plan.targetDifficulty())
                .doubleValue();
        double discrimination = candidate.discrimination() == null ? 0.0 : candidate.discrimination().doubleValue();
        double exposurePenalty = 1.0 / (1.0 + Math.max(0, candidate.exposureCount()));
        return (difficultyCloseness * 0.5) + (discrimination * 0.3) + (exposurePenalty * 0.2);
    }

    private long seedFor(PaperAssemblyPlan plan) {
        return Objects.hash(plan.templateId(), plan.courseId(), plan.candidates().size(), plan.totalScore(), plan.durationMinutes());
    }

    private int safeCount(Integer questionCount) {
        return questionCount == null ? 0 : Math.max(0, questionCount);
    }

    private CandidateQuestionView pickRandomCandidate(List<CandidateQuestionView> candidates, PaperAssemblyPlan plan, Random random) {
        List<CandidateQuestionView> rankedCandidates = new ArrayList<>(candidates);
        rankedCandidates.sort(Comparator.comparingDouble(candidate -> -heuristicScore(candidate, plan)));
        int topPoolSize = Math.min(3, rankedCandidates.size());
        return rankedCandidates.get(random.nextInt(topPoolSize));
    }

    private FitnessBreakdown zeroFitness() {
        return new FitnessBreakdown(
                BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP));
    }

    public record GenerationParameters(int populationSize, int maxGenerations) {

        public static GenerationParameters defaultParameters() {
            return new GenerationParameters(POPULATION_SIZE, MAX_GENERATIONS);
        }

        public static GenerationParameters normalize(GenerationParameters parameters) {
            if (parameters == null) {
                return defaultParameters();
            }
            return new GenerationParameters(
                    Math.max(1, parameters.populationSize()),
                    Math.max(1, parameters.maxGenerations()));
        }
    }
}
