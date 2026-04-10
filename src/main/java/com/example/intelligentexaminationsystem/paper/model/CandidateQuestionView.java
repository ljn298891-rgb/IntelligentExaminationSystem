package com.example.intelligentexaminationsystem.paper.model;

import java.math.BigDecimal;
import java.util.List;

public record CandidateQuestionView(
        Long questionId,
        Long courseId,
        String questionType,
        BigDecimal score,
        BigDecimal discrimination,
        BigDecimal difficulty,
        Integer exposureCount,
        List<Long> knowledgeIds
) {
}
