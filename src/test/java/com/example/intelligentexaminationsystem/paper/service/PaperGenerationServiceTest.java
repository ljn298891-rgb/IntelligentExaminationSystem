package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.domain.paper.PaperTemplate;
import com.example.intelligentexaminationsystem.domain.paper.PaperTemplateRule;
import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.repository.paper.PaperTemplateRepository;
import com.example.intelligentexaminationsystem.repository.paper.PaperTemplateRuleRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionKnowledgeRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaperGenerationServiceTest {

    @Mock
    private PaperTemplateRepository paperTemplateRepository;

    @Mock
    private PaperTemplateRuleRepository paperTemplateRuleRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuestionKnowledgeRepository questionKnowledgeRepository;

    @InjectMocks
    private QuestionCandidateService questionCandidateService;

    @Test
    void shouldBuildAssemblyPlanWithEligibleCandidatesOnly() {
        PaperTemplate template = PaperTemplate.create(
                "Database Final Paper",
                7L,
                new BigDecimal("0.60"),
                new BigDecimal("100.00"),
                120,
                "ACTIVE");
        template.setId(101L);

        PaperTemplateRule singleChoiceRule = PaperTemplateRule.create(
                101L,
                "SINGLE_CHOICE",
                1,
                new BigDecimal("2.00"),
                "[11,12]");
        PaperTemplateRule multiChoiceRule = PaperTemplateRule.create(
                101L,
                "MULTI_CHOICE",
                1,
                new BigDecimal("3.00"),
                "[21]");

        Question eligibleSingleChoice = Question.create(
                7L,
                "SINGLE_CHOICE",
                "Q1",
                "0.40",
                "ACTIVE",
                new BigDecimal("2.00"),
                new BigDecimal("0.20"));
        eligibleSingleChoice.setId(1L);

        Question ineligibleType = Question.create(
                7L,
                "TRUE_FALSE",
                "Q2",
                "0.50",
                "ACTIVE",
                new BigDecimal("1.00"),
                new BigDecimal("0.10"));
        ineligibleType.setId(2L);

        Question inactiveQuestion = Question.create(
                7L,
                "SINGLE_CHOICE",
                "Q4",
                "0.40",
                "INACTIVE",
                new BigDecimal("2.00"),
                new BigDecimal("0.20"));
        inactiveQuestion.setId(4L);

        Question wrongScoreQuestion = Question.create(
                7L,
                "SINGLE_CHOICE",
                "Q5",
                "0.40",
                "ACTIVE",
                new BigDecimal("2.50"),
                new BigDecimal("0.20"));
        wrongScoreQuestion.setId(5L);

        Question eligibleMultiChoice = Question.create(
                7L,
                "MULTI_CHOICE",
                "Q3",
                "0.55",
                "ACTIVE",
                new BigDecimal("3.00"),
                new BigDecimal("0.30"));
        eligibleMultiChoice.setId(3L);

        when(paperTemplateRuleRepository.findByTemplateId(101L)).thenReturn(List.of(singleChoiceRule, multiChoiceRule));
        when(questionRepository.findByCourseId(7L)).thenReturn(List.of(eligibleSingleChoice, ineligibleType, inactiveQuestion, wrongScoreQuestion, eligibleMultiChoice));
        when(questionKnowledgeRepository.findByQuestionIdIn(List.of(1L, 2L, 4L, 5L, 3L))).thenReturn(List.of(
                QuestionKnowledge.create(1L, 11L, new BigDecimal("0.60")),
                QuestionKnowledge.create(1L, 12L, new BigDecimal("0.40")),
                QuestionKnowledge.create(2L, 11L, new BigDecimal("1.00")),
                QuestionKnowledge.create(4L, 11L, new BigDecimal("1.00")),
                QuestionKnowledge.create(5L, 11L, new BigDecimal("1.00")),
                QuestionKnowledge.create(3L, 21L, new BigDecimal("1.00"))));

        PaperAssemblyPlan plan = questionCandidateService.buildPlan(template);

        assertThat(plan.templateId()).isEqualTo(101L);
        assertThat(plan.courseId()).isEqualTo(7L);
        assertThat(plan.rules()).hasSize(2);
        assertThat(plan.rules().get(0).requiredKnowledgeIds()).containsExactly(11L, 12L);
        assertThat(plan.rules().get(1).requiredKnowledgeIds()).containsExactly(21L);
        assertThat(plan.candidates()).extracting(candidate -> candidate.questionId())
                .containsExactly(1L, 3L);
        assertThat(plan.candidates()).allSatisfy(candidate -> {
            assertThat(candidate.courseId()).isEqualTo(7L);
            assertThat(candidate.exposureCount()).isZero();
            assertThat(candidate.knowledgeIds()).isNotEmpty();
        });

        verify(questionKnowledgeRepository).findByQuestionIdIn(List.of(1L, 2L, 4L, 5L, 3L));
    }
}
