package com.example.intelligentexaminationsystem.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateKnowledgePointRequest(
        @NotNull Long courseId,
        Long parentId,
        @NotBlank String code,
        @NotBlank String name,
        @NotNull Integer level
) {
}
