package com.example.intelligentexaminationsystem.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateQuestionRequest(
        @NotNull Long courseId,
        @NotBlank String type,
        @NotBlank String stem,
        @NotBlank String difficulty,
        @NotBlank String status,
        @NotNull BigDecimal score,
        BigDecimal discrimination
) {
}
