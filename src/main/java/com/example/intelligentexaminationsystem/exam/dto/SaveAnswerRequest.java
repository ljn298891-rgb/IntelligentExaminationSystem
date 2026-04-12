package com.example.intelligentexaminationsystem.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SaveAnswerRequest(
        @NotNull Long questionId,
        @NotBlank String answerContent
) {
}
