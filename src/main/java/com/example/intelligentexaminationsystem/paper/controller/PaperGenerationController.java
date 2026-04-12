package com.example.intelligentexaminationsystem.paper.controller;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import com.example.intelligentexaminationsystem.paper.dto.GeneratePaperRequest;
import com.example.intelligentexaminationsystem.paper.dto.GenerationSummaryResponse;
import com.example.intelligentexaminationsystem.paper.service.PaperGenerationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/papers")
public class PaperGenerationController {

    private final PaperGenerationService paperGenerationService;

    public PaperGenerationController(PaperGenerationService paperGenerationService) {
        this.paperGenerationService = paperGenerationService;
    }

    @PostMapping("/generate")
    public ApiResponse<GenerationSummaryResponse> generate(@Valid @RequestBody GeneratePaperRequest request) {
        return ApiResponse.ok(paperGenerationService.generate(request));
    }
}
