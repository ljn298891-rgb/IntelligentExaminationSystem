package com.example.intelligentexaminationsystem.paper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record PaperTemplateRuleRequest(
        @NotBlank String questionType,
        @NotNull Integer questionCount,
        @NotNull BigDecimal scorePerQuestion,
        @NotEmpty List<Long> requiredKnowledgeIds
) {
}
