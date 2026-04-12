package com.example.intelligentexaminationsystem.exam.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ExamSessionDetailResponse(
        Long sessionId,
        Long examId,
        Long studentId,
        String examTitle,
        Long generatedPaperId,
        Integer durationMinutes,
        Integer questionCount,
        LocalDateTime startedAt,
        LocalDateTime expectedEndAt,
        String status,
        Boolean submitLocked,
        Integer remainingSeconds,
        List<ExamSessionQuestionResponse> questions
) {
}
