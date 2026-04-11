package com.example.intelligentexaminationsystem.exam.dto;

public record ExamDetailResponse(
        String title,
        Integer durationMinutes,
        Long generatedPaperId,
        Integer questionCount
) {
}
