package com.example.intelligentexaminationsystem.paper.dto;

import java.math.BigDecimal;

public record GenerationSummaryResponse(
        Long paperId,
        Long templateId,
        BigDecimal fitness,
        int generationCount,
        int questionCount,
        String status
) {
}
