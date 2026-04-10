package com.example.intelligentexaminationsystem.paper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record GeneratePaperRequest(
        @NotNull Long templateId,
        @NotBlank String generator,
        @NotNull @Positive Integer populationSize,
        @NotNull @Positive Integer maxGenerations
) {
}
