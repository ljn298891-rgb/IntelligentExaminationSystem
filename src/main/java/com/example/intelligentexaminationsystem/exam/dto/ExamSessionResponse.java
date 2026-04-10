package com.example.intelligentexaminationsystem.exam.dto;

import java.time.LocalDateTime;

public record ExamSessionResponse(
        Long sessionId,
        Long examId,
        Long studentId,
        String status,
        LocalDateTime startedAt,
        LocalDateTime submittedAt,
        Integer remainingSeconds
) {
}
