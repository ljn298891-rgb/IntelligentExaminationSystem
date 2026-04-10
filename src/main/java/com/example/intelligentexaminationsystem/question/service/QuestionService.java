package com.example.intelligentexaminationsystem.question.service;

import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.question.dto.CreateQuestionRequest;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Question create(CreateQuestionRequest request) {
        Question question = Question.create(
                request.courseId(),
                request.type(),
                request.stem(),
                request.difficulty().toPlainString(),
                request.status(),
                request.score(),
                request.discrimination());
        return questionRepository.save(question);
    }

    public List<Question> listByCourse(Long courseId) {
        return questionRepository.findByCourseId(courseId);
    }
}
