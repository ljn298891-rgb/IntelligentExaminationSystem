package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaper;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaperQuestion;
import com.example.intelligentexaminationsystem.domain.paper.PaperGenerationLog;
import com.example.intelligentexaminationsystem.domain.paper.PaperTemplate;
import com.example.intelligentexaminationsystem.paper.dto.GeneratePaperRequest;
import com.example.intelligentexaminationsystem.paper.dto.GenerationSummaryResponse;
import com.example.intelligentexaminationsystem.paper.model.CandidateQuestionView;
import com.example.intelligentexaminationsystem.paper.model.FitnessBreakdown;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.paper.model.PaperChromosome;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperQuestionRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperRepository;
import com.example.intelligentexaminationsystem.repository.paper.PaperGenerationLogRepository;
import com.example.intelligentexaminationsystem.repository.paper.PaperTemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaperGenerationServiceTest {

    @Mock
    private PaperTemplateRepository paperTemplateRepository;

    @Mock
    private QuestionCandidateService questionCandidateService;

    @Mock
    private GeneticPaperAssemblyService geneticPaperAssemblyService;

    @Mock
    private GeneratedPaperRepository generatedPaperRepository;

    @Mock
    private GeneratedPaperQuestionRepository generatedPaperQuestionRepository;

    @Mock
    private PaperGenerationLogRepository paperGenerationLogRepository;

    @InjectMocks
    private PaperGenerationService paperGenerationService;

    @Test
    void shouldPersistGeneratedPaperQuestionsAndLog() {
        PaperTemplate template = PaperTemplate.create(
                "Database Final Paper",
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("100.00"),
                120,
                "ACTIVE");
        template.setId(101L);

        PaperAssemblyPlan plan = new PaperAssemblyPlan(
                101L,
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("100.00"),
                120,
                List.of(new PaperAssemblyPlan.RuleRequirement("SINGLE_CHOICE", 2, new BigDecimal("5.00"), List.of(11L))),
                List.of(
                        new CandidateQuestionView(10L, 7L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.20"), new BigDecimal("0.60"), 0, List.of(11L)),
                        new CandidateQuestionView(11L, 7L, "SINGLE_CHOICE", new BigDecimal("5.00"), new BigDecimal("0.25"), new BigDecimal("0.58"), 1, List.of(11L))));

        PaperChromosome chromosome = new PaperChromosome(
                List.of(10L, 11L),
                new FitnessBreakdown(
                        new BigDecimal("0.9234"),
                        new BigDecimal("0.9000"),
                        new BigDecimal("0.9000"),
                        new BigDecimal("0.9000"),
                        new BigDecimal("0.9000"),
                        new BigDecimal("0.9000"),
                        new BigDecimal("0.9000"),
                        new BigDecimal("0.9000")),
                3,
                true);

        when(paperTemplateRepository.findById(101L)).thenReturn(Optional.of(template));
        when(questionCandidateService.buildPlan(template)).thenReturn(plan);
        when(geneticPaperAssemblyService.generate(
                org.mockito.ArgumentMatchers.eq(plan),
                org.mockito.ArgumentMatchers.any(GeneticPaperAssemblyService.GenerationParameters.class)))
                .thenReturn(chromosome);
        when(generatedPaperRepository.save(any(GeneratedPaper.class))).thenAnswer(invocation -> {
            GeneratedPaper generatedPaper = invocation.getArgument(0);
            generatedPaper.setId(501L);
            return generatedPaper;
        });
        when(generatedPaperQuestionRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(paperGenerationLogRepository.save(any(PaperGenerationLog.class))).thenAnswer(invocation -> {
            PaperGenerationLog log = invocation.getArgument(0);
            log.setId(701L);
            return log;
        });

        GenerationSummaryResponse response = paperGenerationService.generate(new GeneratePaperRequest(
                101L,
                "teacher1",
                40,
                80));

        assertThat(response.paperId()).isEqualTo(501L);
        assertThat(response.templateId()).isEqualTo(101L);
        assertThat(response.fitness()).isEqualByComparingTo("0.9234");
        assertThat(response.generationCount()).isEqualTo(3);
        assertThat(response.questionCount()).isEqualTo(2);
        assertThat(response.status()).isEqualTo("GENERATED");

        ArgumentCaptor<GeneticPaperAssemblyService.GenerationParameters> parameterCaptor =
                ArgumentCaptor.forClass(GeneticPaperAssemblyService.GenerationParameters.class);
        verify(geneticPaperAssemblyService).generate(org.mockito.ArgumentMatchers.eq(plan), parameterCaptor.capture());
        assertThat(parameterCaptor.getValue().populationSize()).isEqualTo(40);
        assertThat(parameterCaptor.getValue().maxGenerations()).isEqualTo(80);

        ArgumentCaptor<GeneratedPaper> paperCaptor = ArgumentCaptor.forClass(GeneratedPaper.class);
        verify(generatedPaperRepository).save(paperCaptor.capture());
        assertThat(paperCaptor.getValue().getTemplateId()).isEqualTo(101L);
        assertThat(paperCaptor.getValue().getQuestionCount()).isEqualTo(2);
        assertThat(paperCaptor.getValue().getStatus()).isEqualTo("GENERATED");

        ArgumentCaptor<List<GeneratedPaperQuestion>> questionCaptor = ArgumentCaptor.forClass(List.class);
        verify(generatedPaperQuestionRepository).saveAll(questionCaptor.capture());
        assertThat(questionCaptor.getValue()).hasSize(2);
        assertThat(questionCaptor.getValue()).extracting(GeneratedPaperQuestion::getQuestionId).containsExactly(10L, 11L);
        assertThat(questionCaptor.getValue()).extracting(GeneratedPaperQuestion::getGeneratedPaperId).containsOnly(501L);

        ArgumentCaptor<PaperGenerationLog> logCaptor = ArgumentCaptor.forClass(PaperGenerationLog.class);
        verify(paperGenerationLogRepository).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getTemplateId()).isEqualTo(101L);
        assertThat(logCaptor.getValue().getGeneratedPaperId()).isEqualTo(501L);
        assertThat(logCaptor.getValue().getStatus()).isEqualTo("SUCCESS");
    }
}
