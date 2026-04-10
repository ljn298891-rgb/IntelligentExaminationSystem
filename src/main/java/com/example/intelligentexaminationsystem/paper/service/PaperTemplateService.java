package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.domain.paper.PaperTemplate;
import com.example.intelligentexaminationsystem.domain.paper.PaperTemplateRule;
import com.example.intelligentexaminationsystem.paper.dto.CreatePaperTemplateRequest;
import com.example.intelligentexaminationsystem.paper.dto.PaperTemplateRuleRequest;
import com.example.intelligentexaminationsystem.repository.paper.PaperTemplateRepository;
import com.example.intelligentexaminationsystem.repository.paper.PaperTemplateRuleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaperTemplateService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final PaperTemplateRepository paperTemplateRepository;
    private final PaperTemplateRuleRepository paperTemplateRuleRepository;

    public PaperTemplateService(PaperTemplateRepository paperTemplateRepository,
                                PaperTemplateRuleRepository paperTemplateRuleRepository) {
        this.paperTemplateRepository = paperTemplateRepository;
        this.paperTemplateRuleRepository = paperTemplateRuleRepository;
    }

    @Transactional
    public PaperTemplate create(CreatePaperTemplateRequest request) {
        PaperTemplate paperTemplate = PaperTemplate.create(
                request.name(),
                request.courseId(),
                request.targetDifficulty(),
                request.totalScore(),
                request.durationMinutes(),
                request.status());

        PaperTemplate savedPaperTemplate = paperTemplateRepository.save(paperTemplate);
        persistRules(savedPaperTemplate.getId(), request.rules());
        return savedPaperTemplate;
    }

    private void persistRules(Long templateId, List<PaperTemplateRuleRequest> ruleRequests) {
        List<PaperTemplateRule> rules = ruleRequests.stream()
                .map(ruleRequest -> toRule(templateId, ruleRequest))
                .toList();
        paperTemplateRuleRepository.saveAll(rules);
    }

    private PaperTemplateRule toRule(Long templateId, PaperTemplateRuleRequest request) {
        return PaperTemplateRule.create(
                templateId,
                request.questionType(),
                request.questionCount(),
                request.scorePerQuestion(),
                serializeKnowledgeIds(request.requiredKnowledgeIds()));
    }

    private String serializeKnowledgeIds(List<Long> requiredKnowledgeIds) {
        try {
            return OBJECT_MAPPER.writeValueAsString(requiredKnowledgeIds);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to serialize paper template rule knowledge IDs", exception);
        }
    }
}
