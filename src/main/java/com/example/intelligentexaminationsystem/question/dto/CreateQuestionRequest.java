package com.example.intelligentexaminationsystem.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateQuestionRequest(
        @NotNull Long courseId,
        @NotBlank String type,
        @NotBlank String stem,
        @NotNull BigDecimal difficulty,
        @NotNull BigDecimal score,
        @NotNull BigDecimal discrimination,
        @NotBlank String status,
        @NotEmpty List<Long> knowledgeIds
) {
}
