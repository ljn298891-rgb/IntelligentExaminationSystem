package com.example.intelligentexaminationsystem.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateExamRequest(
        @NotNull Long generatedPaperId,
        @NotBlank @Size(max = 128) String name,
        @NotBlank @Size(max = 32) String status,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        @NotBlank @Size(max = 32) String scoringStrategy) {
}
