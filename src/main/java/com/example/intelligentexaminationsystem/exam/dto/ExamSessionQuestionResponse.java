package com.example.intelligentexaminationsystem.exam.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ExamSessionQuestionResponse(
        Long questionId,
        Integer displayOrder,
        BigDecimal score,
        String type,
        String stem,
        String difficulty,
        String savedAnswer,
        LocalDateTime answeredAt,
        List<OptionResponse> options
) {
    public record OptionResponse(
            String optionLabel,
            String optionContent
    ) {
    }
}
