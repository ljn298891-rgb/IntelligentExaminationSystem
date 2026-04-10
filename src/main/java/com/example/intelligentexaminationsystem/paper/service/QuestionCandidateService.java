package com.example.intelligentexaminationsystem.paper.service;

import com.example.intelligentexaminationsystem.domain.paper.PaperTemplate;
import com.example.intelligentexaminationsystem.domain.paper.PaperTemplateRule;
import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import com.example.intelligentexaminationsystem.paper.model.CandidateQuestionView;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan;
import com.example.intelligentexaminationsystem.paper.model.PaperAssemblyPlan.RuleRequirement;
import com.example.intelligentexaminationsystem.repository.paper.PaperTemplateRuleRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionKnowledgeRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class QuestionCandidateService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final PaperTemplateRuleRepository paperTemplateRuleRepository;
    private final QuestionRepository questionRepository;
    private final QuestionKnowledgeRepository questionKnowledgeRepository;

    public QuestionCandidateService(PaperTemplateRuleRepository paperTemplateRuleRepository,
                                    QuestionRepository questionRepository,
                                    QuestionKnowledgeRepository questionKnowledgeRepository) {
        this.paperTemplateRuleRepository = paperTemplateRuleRepository;
        this.questionRepository = questionRepository;
        this.questionKnowledgeRepository = questionKnowledgeRepository;
    }

    public PaperAssemblyPlan buildPlan(PaperTemplate template) {
        List<PaperTemplateRule> rules = paperTemplateRuleRepository.findByTemplateId(template.getId());
        List<RuleRequirement> normalizedRules = rules.stream()
                .map(this::toRuleRequirement)
                .toList();

        List<Question> questions = questionRepository.findByCourseId(template.getCourseId());
        Map<Long, List<Long>> knowledgeIdsByQuestionId = loadKnowledgeIdsByQuestionId(questions);
        List<CandidateQuestionView> candidates = questions.stream()
                .filter(question -> isEligible(question, normalizedRules, knowledgeIdsByQuestionId.get(question.getId())))
                .sorted(Comparator.comparing(Question::getId))
                .map(question -> toCandidate(question, knowledgeIdsByQuestionId.get(question.getId())))
                .toList();

        return new PaperAssemblyPlan(
                template.getId(),
                template.getCourseId(),
                template.getTargetDifficulty(),
                template.getTotalScore(),
                template.getDurationMinutes(),
                normalizedRules,
                candidates);
    }

    private Map<Long, List<Long>> loadKnowledgeIdsByQuestionId(List<Question> questions) {
        return questions.stream().collect(Collectors.toMap(
                Question::getId,
                question -> questionKnowledgeRepository.findByQuestionId(question.getId()).stream()
                        .map(QuestionKnowledge::getKnowledgeId)
                        .sorted()
                        .toList()));
    }

    private boolean isEligible(Question question, List<RuleRequirement> rules, List<Long> knowledgeIds) {
        Set<Long> knowledgeSet = knowledgeIds == null ? Set.of() : Set.copyOf(knowledgeIds);
        return rules.stream().anyMatch(rule ->
                rule.questionType().equals(question.getType())
                        && knowledgeSet.containsAll(rule.requiredKnowledgeIds()));
    }

    private CandidateQuestionView toCandidate(Question question, List<Long> knowledgeIds) {
        return new CandidateQuestionView(
                question.getId(),
                question.getCourseId(),
                question.getType(),
                question.getScore(),
                question.getDiscrimination(),
                new BigDecimal(question.getDifficulty()),
                question.getExposureCount(),
                knowledgeIds == null ? List.of() : knowledgeIds);
    }

    private RuleRequirement toRuleRequirement(PaperTemplateRule rule) {
        return new RuleRequirement(
                rule.getQuestionType(),
                rule.getQuestionCount(),
                rule.getScorePerQuestion(),
                parseKnowledgeIds(rule.getRequiredKnowledgeIds()));
    }

    private List<Long> parseKnowledgeIds(String requiredKnowledgeIdsJson) {
        try {
            return OBJECT_MAPPER.readValue(requiredKnowledgeIdsJson, new TypeReference<>() {
            });
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to parse paper template rule knowledge IDs", exception);
        }
    }
}
