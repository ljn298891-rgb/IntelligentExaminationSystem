package com.example.intelligentexaminationsystem.question.service;

import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import com.example.intelligentexaminationsystem.question.dto.CreateQuestionRequest;
import com.example.intelligentexaminationsystem.repository.question.QuestionKnowledgeRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuestionServiceTest {

    private final QuestionRepository questionRepository = mock(QuestionRepository.class);
    private final QuestionKnowledgeRepository questionKnowledgeRepository = mock(QuestionKnowledgeRepository.class);
    private final QuestionService questionService = new QuestionService(questionRepository, questionKnowledgeRepository);

    @Test
    void shouldPersistQuestionKnowledgeLinksWhenCreatingQuestion() {
        CreateQuestionRequest request = new CreateQuestionRequest(
                7L,
                "single_choice",
                "What is 1 + 1?",
                new BigDecimal("0.80"),
                new BigDecimal("5.00"),
                new BigDecimal("0.20"),
                "ACTIVE",
                List.of(11L, 12L));

        Question savedQuestion = Question.create(
                7L,
                "single_choice",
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
    }
}
