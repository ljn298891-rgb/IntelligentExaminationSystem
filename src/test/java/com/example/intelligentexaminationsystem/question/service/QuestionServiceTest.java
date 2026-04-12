package com.example.intelligentexaminationsystem.question.service;

import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import com.example.intelligentexaminationsystem.domain.question.QuestionOption;
import com.example.intelligentexaminationsystem.question.dto.CreateQuestionRequest;
import com.example.intelligentexaminationsystem.repository.question.QuestionKnowledgeRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionOptionRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuestionServiceTest {

    private final QuestionRepository questionRepository = mock(QuestionRepository.class);
    private final QuestionKnowledgeRepository questionKnowledgeRepository = mock(QuestionKnowledgeRepository.class);
    private final QuestionOptionRepository questionOptionRepository = mock(QuestionOptionRepository.class);
    private final QuestionService questionService = new QuestionService(
            questionRepository,
            questionKnowledgeRepository,
            questionOptionRepository);

    @Test
    void shouldPersistQuestionKnowledgeLinksAndOptionsWhenCreatingQuestion() {
        CreateQuestionRequest request = new CreateQuestionRequest(
                7L,
                "SINGLE_CHOICE",
                "What is 1 + 1?",
                new BigDecimal("0.80"),
                new BigDecimal("5.00"),
                new BigDecimal("0.20"),
                "ACTIVE",
                List.of(11L, 12L),
                List.of(
                        new CreateQuestionRequest.QuestionOptionRequest("A", "1", false),
                        new CreateQuestionRequest.QuestionOptionRequest("B", "2", true),
                        new CreateQuestionRequest.QuestionOptionRequest("C", "3", false),
                        new CreateQuestionRequest.QuestionOptionRequest("D", "4", false)));

        Question savedQuestion = Question.create(
                7L,
                "SINGLE_CHOICE",
                "What is 1 + 1?",
                "0.80",
                "ACTIVE",
                new BigDecimal("5.00"),
                new BigDecimal("0.20"));
        savedQuestion.setId(99L);
        when(questionRepository.save(org.mockito.ArgumentMatchers.any(Question.class))).thenReturn(savedQuestion);

        Question result = questionService.create(request);

        assertThat(result.getId()).isEqualTo(99L);

        ArgumentCaptor<List<QuestionKnowledge>> captor = ArgumentCaptor.forClass(List.class);
        verify(questionKnowledgeRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(2);
        assertThat(captor.getValue())
                .extracting(QuestionKnowledge::getQuestionId, QuestionKnowledge::getKnowledgeId, QuestionKnowledge::getWeight)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(99L, 11L, new BigDecimal("0.50")),
                        org.assertj.core.groups.Tuple.tuple(99L, 12L, new BigDecimal("0.50")));

        ArgumentCaptor<List<QuestionOption>> optionCaptor = ArgumentCaptor.forClass(List.class);
        verify(questionOptionRepository).saveAll(optionCaptor.capture());
        assertThat(optionCaptor.getValue())
                .extracting(QuestionOption::getQuestionId, QuestionOption::getOptionLabel, QuestionOption::getOptionContent, QuestionOption::getCorrect)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(99L, "A", "1", false),
                        org.assertj.core.groups.Tuple.tuple(99L, "B", "2", true),
                        org.assertj.core.groups.Tuple.tuple(99L, "C", "3", false),
                        org.assertj.core.groups.Tuple.tuple(99L, "D", "4", false));
    }

    @Test
    void shouldRejectSingleChoiceQuestionsWithoutExactlyOneCorrectOption() {
        CreateQuestionRequest request = new CreateQuestionRequest(
                7L,
                "SINGLE_CHOICE",
                "What is 1 + 1?",
                new BigDecimal("0.80"),
                new BigDecimal("5.00"),
                new BigDecimal("0.20"),
                "ACTIVE",
                List.of(11L, 12L),
                List.of(
                        new CreateQuestionRequest.QuestionOptionRequest("A", "1", true),
                        new CreateQuestionRequest.QuestionOptionRequest("B", "2", true)));

        assertThatThrownBy(() -> questionService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Single choice");

        verify(questionRepository, never()).save(org.mockito.ArgumentMatchers.any(Question.class));
    }
}
