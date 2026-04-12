package com.example.intelligentexaminationsystem.question.controller;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.question.dto.CreateQuestionRequest;
import com.example.intelligentexaminationsystem.question.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping
    public ApiResponse<Question> create(@Valid @RequestBody CreateQuestionRequest request) {
        return ApiResponse.ok(questionService.create(request));
    }
}
