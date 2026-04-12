package com.example.intelligentexaminationsystem.exam.dto;

import java.time.LocalDateTime;

public record ExamListItemResponse(
        Long examId,
        String title,
        String status,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Integer durationMinutes,
        Integer questionCount
) {
}
