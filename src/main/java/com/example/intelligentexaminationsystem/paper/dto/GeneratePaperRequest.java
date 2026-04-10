package com.example.intelligentexaminationsystem.paper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GeneratePaperRequest(
        @NotNull Long templateId,
        @NotBlank String generator,
        @NotNull Integer populationSize,
        @NotNull Integer maxGenerations
) {
}
