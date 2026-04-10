package com.example.intelligentexaminationsystem.paper.controller;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import com.example.intelligentexaminationsystem.domain.paper.PaperTemplate;
import com.example.intelligentexaminationsystem.paper.dto.CreatePaperTemplateRequest;
import com.example.intelligentexaminationsystem.paper.service.PaperTemplateService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/paper-templates")
public class PaperTemplateController {

    private final PaperTemplateService paperTemplateService;

    public PaperTemplateController(PaperTemplateService paperTemplateService) {
        this.paperTemplateService = paperTemplateService;
    }

    @PostMapping
    public ApiResponse<PaperTemplate> create(@Valid @RequestBody CreatePaperTemplateRequest request) {
        return ApiResponse.ok(paperTemplateService.create(request));
    }
}
