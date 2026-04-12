package com.example.intelligentexaminationsystem.exam.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExamSubmissionResponse(
        Long sessionId,
        Long examId,
        Long studentId,
        String status,
        BigDecimal totalScore,
        BigDecimal objectiveScore,
        BigDecimal subjectiveScore,
        LocalDateTime submittedAt,
        Long analysisSnapshotId
) {
}
