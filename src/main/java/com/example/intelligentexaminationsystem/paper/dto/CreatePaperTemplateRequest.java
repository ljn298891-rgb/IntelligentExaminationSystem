package com.example.intelligentexaminationsystem.paper.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record CreatePaperTemplateRequest(
        @NotBlank String name,
        @NotNull Long courseId,
        @NotNull BigDecimal targetDifficulty,
        @NotNull BigDecimal totalScore,
        @NotNull Integer durationMinutes,
        @NotBlank String status,
        @NotEmpty @Size(min = 1) List<@Valid PaperTemplateRuleRequest> rules
) {
}
