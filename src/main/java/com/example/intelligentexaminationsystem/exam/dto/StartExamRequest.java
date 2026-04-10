package com.example.intelligentexaminationsystem.exam.dto;

import jakarta.validation.constraints.NotNull;

public record StartExamRequest(
        @NotNull Long examId,
        @NotNull Long studentId
) {
}
