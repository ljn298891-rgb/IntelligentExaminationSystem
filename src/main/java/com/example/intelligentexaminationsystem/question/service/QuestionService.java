package com.example.intelligentexaminationsystem.question.service;

import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import com.example.intelligentexaminationsystem.question.dto.CreateQuestionRequest;
import com.example.intelligentexaminationsystem.repository.question.QuestionKnowledgeRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionKnowledgeRepository questionKnowledgeRepository;

    public QuestionService(QuestionRepository questionRepository, QuestionKnowledgeRepository questionKnowledgeRepository) {
        this.questionRepository = questionRepository;
        this.questionKnowledgeRepository = questionKnowledgeRepository;
    }

    @Transactional
    public Question create(CreateQuestionRequest request) {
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
}
