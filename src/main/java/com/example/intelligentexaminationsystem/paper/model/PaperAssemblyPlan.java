package com.example.intelligentexaminationsystem.paper.model;

import java.math.BigDecimal;
import java.util.List;

public record PaperAssemblyPlan(
        Long templateId,
        Long courseId,
        BigDecimal targetDifficulty,
        BigDecimal totalScore,
        Integer durationMinutes,
        List<RuleRequirement> rules,
        List<CandidateQuestionView> candidates
) {
    public record RuleRequirement(
            String questionType,
            Integer questionCount,
            BigDecimal scorePerQuestion,
            List<Long> requiredKnowledgeIds
    ) {
    }
}
