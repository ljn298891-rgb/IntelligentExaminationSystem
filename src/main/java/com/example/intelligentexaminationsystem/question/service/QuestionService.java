package com.example.intelligentexaminationsystem.question.service;

import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import com.example.intelligentexaminationsystem.domain.question.QuestionOption;
import com.example.intelligentexaminationsystem.question.dto.CreateQuestionRequest;
import com.example.intelligentexaminationsystem.repository.question.QuestionKnowledgeRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionOptionRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionKnowledgeRepository questionKnowledgeRepository;
    private final QuestionOptionRepository questionOptionRepository;

    public QuestionService(QuestionRepository questionRepository,
                           QuestionKnowledgeRepository questionKnowledgeRepository,
                           QuestionOptionRepository questionOptionRepository) {
        this.questionRepository = questionRepository;
        this.questionKnowledgeRepository = questionKnowledgeRepository;
        this.questionOptionRepository = questionOptionRepository;
    }

    @Transactional
    public Question create(CreateQuestionRequest request) {
        validateQuestionOptions(request);
        Question question = Question.create(
                request.courseId(),
                request.type(),
                request.stem(),
                request.difficulty().toPlainString(),
                request.status(),
                request.score(),
                request.discrimination());
        Question savedQuestion = questionRepository.save(question);
        persistKnowledgeLinks(savedQuestion.getId(), request.knowledgeIds());
        persistOptions(savedQuestion.getId(), request.options());
        return savedQuestion;
    }

    public List<Question> listByCourse(Long courseId) {
        return questionRepository.findByCourseId(courseId);
    }

    private void persistKnowledgeLinks(Long questionId, List<Long> knowledgeIds) {
        BigDecimal weight = BigDecimal.ONE.divide(BigDecimal.valueOf(knowledgeIds.size()), 2, RoundingMode.HALF_UP);
        List<QuestionKnowledge> links = knowledgeIds.stream()
                .map(knowledgeId -> QuestionKnowledge.create(questionId, knowledgeId, weight))
                .toList();
        questionKnowledgeRepository.saveAll(links);
    }

    private void persistOptions(Long questionId, List<CreateQuestionRequest.QuestionOptionRequest> optionRequests) {
        if (optionRequests == null || optionRequests.isEmpty()) {
            return;
        }

        List<QuestionOption> options = optionRequests.stream()
                .map(optionRequest -> QuestionOption.create(
                        questionId,
                        optionRequest.label().trim(),
                        optionRequest.content().trim(),
                        optionRequest.isCorrect()))
                .toList();
        questionOptionRepository.saveAll(options);
    }

    private void validateQuestionOptions(CreateQuestionRequest request) {
        String type = request.type() == null ? "" : request.type().trim().toUpperCase(Locale.ROOT);
        if (!"SINGLE_CHOICE".equals(type)) {
            return;
        }

        List<CreateQuestionRequest.QuestionOptionRequest> options = request.options();
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("Single choice questions require at least two options.");
        }

        long correctCount = options.stream()
                .filter(option -> Boolean.TRUE.equals(option.isCorrect()))
                .count();
        if (correctCount != 1) {
            throw new IllegalArgumentException("Single choice questions must have exactly one correct option.");
        }
    }
}
