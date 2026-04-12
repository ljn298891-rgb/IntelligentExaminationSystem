package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaper;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaperQuestion;
import com.example.intelligentexaminationsystem.domain.paper.PaperGenerationLog;
import com.example.intelligentexaminationsystem.domain.paper.PaperTemplate;
import com.example.intelligentexaminationsystem.paper.dto.GeneratePaperRequest;
import com.example.intelligentexaminationsystem.paper.dto.GenerationSummaryResponse;
import com.example.intelligentexaminationsystem.paper.model.CandidateQuestionView;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.paper.model.PaperChromosome;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperQuestionRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperRepository;
import com.example.intelligentexaminationsystem.repository.paper.PaperGenerationLogRepository;
import com.example.intelligentexaminationsystem.repository.paper.PaperTemplateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class PaperGenerationService {

    private static final String GENERATED_PAPER_STATUS = "GENERATED";
    private static final String GENERATION_SUCCESS_STATUS = "SUCCESS";

    private final PaperTemplateRepository paperTemplateRepository;
    private final QuestionCandidateService questionCandidateService;
    private final GeneticPaperAssemblyService geneticPaperAssemblyService;
    private final GeneratedPaperRepository generatedPaperRepository;
    private final GeneratedPaperQuestionRepository generatedPaperQuestionRepository;
    private final PaperGenerationLogRepository paperGenerationLogRepository;

    public PaperGenerationService(PaperTemplateRepository paperTemplateRepository,
                                  QuestionCandidateService questionCandidateService,
                                  GeneticPaperAssemblyService geneticPaperAssemblyService,
                                  GeneratedPaperRepository generatedPaperRepository,
                                  GeneratedPaperQuestionRepository generatedPaperQuestionRepository,
                                  PaperGenerationLogRepository paperGenerationLogRepository) {
        this.paperTemplateRepository = paperTemplateRepository;
        this.questionCandidateService = questionCandidateService;
        this.geneticPaperAssemblyService = geneticPaperAssemblyService;
        this.generatedPaperRepository = generatedPaperRepository;
        this.generatedPaperQuestionRepository = generatedPaperQuestionRepository;
        this.paperGenerationLogRepository = paperGenerationLogRepository;
    }

    @Transactional
    public GenerationSummaryResponse generate(GeneratePaperRequest request) {
        PaperTemplate template = paperTemplateRepository.findById(request.templateId())
                .orElseThrow(() -> new NoSuchElementException("Paper template not found: " + request.templateId()));
        PaperAssemblyPlan plan = questionCandidateService.buildPlan(template);
        PaperChromosome chromosome = geneticPaperAssemblyService.generate(
                plan,
                new GeneticPaperAssemblyService.GenerationParameters(
                        request.populationSize(),
                        request.maxGenerations()));

        GeneratedPaper savedPaper = generatedPaperRepository.save(buildGeneratedPaper(template, request, chromosome));
        generatedPaperQuestionRepository.saveAll(buildGeneratedPaperQuestions(savedPaper.getId(), plan, chromosome));
        paperGenerationLogRepository.save(buildGenerationLog(template, savedPaper, request, chromosome));

        return new GenerationSummaryResponse(
                savedPaper.getId(),
                template.getId(),
                fitnessValue(chromosome),
                chromosome.generation(),
                chromosome.questionIds().size(),
                savedPaper.getStatus());
    }

    private GeneratedPaper buildGeneratedPaper(PaperTemplate template,
                                               GeneratePaperRequest request,
                                               PaperChromosome chromosome) {
        return GeneratedPaper.create(
                template.getId(),
                request.generator(),
                template.getTotalScore(),
                fitnessValue(chromosome),
                chromosome.generation(),
                chromosome.questionIds().size(),
                template.getDurationMinutes(),
                GENERATED_PAPER_STATUS);
    }

    private List<GeneratedPaperQuestion> buildGeneratedPaperQuestions(Long generatedPaperId,
                                                                      PaperAssemblyPlan plan,
                                                                      PaperChromosome chromosome) {
        Map<Long, CandidateQuestionView> candidateById = plan.candidates().stream()
                .collect(Collectors.toMap(CandidateQuestionView::questionId, candidate -> candidate));

        return java.util.stream.IntStream.range(0, chromosome.questionIds().size())
                .mapToObj(index -> buildGeneratedPaperQuestion(
                        generatedPaperId,
                        candidateById,
                        chromosome.questionIds().get(index),
                        index + 1))
                .toList();
    }

    private GeneratedPaperQuestion buildGeneratedPaperQuestion(Long generatedPaperId,
                                                               Map<Long, CandidateQuestionView> candidateById,
                                                               Long questionId,
                                                               int displayOrder) {
        CandidateQuestionView candidate = candidateById.get(questionId);
        if (candidate == null) {
            throw new IllegalStateException("Missing candidate question for generated paper question: " + questionId);
        }

        return GeneratedPaperQuestion.create(generatedPaperId, questionId, displayOrder, candidate.score());
    }

    private PaperGenerationLog buildGenerationLog(PaperTemplate template,
                                                  GeneratedPaper generatedPaper,
                                                  GeneratePaperRequest request,
                                                  PaperChromosome chromosome) {
        return PaperGenerationLog.create(
                template.getId(),
                generatedPaper.getId(),
                request.generator(),
                GENERATION_SUCCESS_STATUS,
                "Generated paper " + generatedPaper.getId()
                + " with populationSize=" + request.populationSize()
                + ", maxGenerations=" + request.maxGenerations()
                + ", generationCount=" + chromosome.generation());
    }

    private BigDecimal fitnessValue(PaperChromosome chromosome) {
        if (chromosome.fitness() == null || chromosome.fitness().totalFitness() == null) {
            return BigDecimal.ZERO;
        }
        return chromosome.fitness().totalFitness();
    }
}
