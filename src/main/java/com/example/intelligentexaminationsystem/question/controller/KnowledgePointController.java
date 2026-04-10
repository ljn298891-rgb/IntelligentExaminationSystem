package com.example.intelligentexaminationsystem.question.controller;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import com.example.intelligentexaminationsystem.domain.question.KnowledgePoint;
import com.example.intelligentexaminationsystem.question.dto.CreateKnowledgePointRequest;
import com.example.intelligentexaminationsystem.question.service.KnowledgePointService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/question/knowledge-points")
public class KnowledgePointController {

    private final KnowledgePointService knowledgePointService;

    public KnowledgePointController(KnowledgePointService knowledgePointService) {
        this.knowledgePointService = knowledgePointService;
    }

    @PostMapping
    public ApiResponse<KnowledgePoint> create(@Valid @RequestBody CreateKnowledgePointRequest request) {
        return ApiResponse.ok(knowledgePointService.create(request));
    }
}
