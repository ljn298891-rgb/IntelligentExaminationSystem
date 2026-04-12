package com.example.intelligentexaminationsystem.domain.paper;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "paper_template_rule")
public class PaperTemplateRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_id", nullable = false)
    private Long templateId;

    @Column(name = "question_type", nullable = false, length = 32)
    private String questionType;

    @Column(name = "question_count", nullable = false)
    private Integer questionCount;

    @Column(name = "score_per_question", nullable = false, precision = 10, scale = 2)
    private BigDecimal scorePerQuestion;

    @Column(name = "required_knowledge_ids", nullable = false, columnDefinition = "longtext")
    private String requiredKnowledgeIds = "[]";

    protected PaperTemplateRule() {
    }

    public static PaperTemplateRule create(Long templateId,
                                           String questionType,
                                           Integer questionCount,
                                           BigDecimal scorePerQuestion,
                                           String requiredKnowledgeIds) {
        PaperTemplateRule paperTemplateRule = new PaperTemplateRule();
        paperTemplateRule.setTemplateId(templateId);
        paperTemplateRule.setQuestionType(questionType);
        paperTemplateRule.setQuestionCount(questionCount);
        paperTemplateRule.setScorePerQuestion(scorePerQuestion);
        paperTemplateRule.setRequiredKnowledgeIds(requiredKnowledgeIds);
        return paperTemplateRule;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getQuestionType() {
        return questionType;
    }

    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }

    public BigDecimal getScorePerQuestion() {
        return scorePerQuestion;
    }

    public void setScorePerQuestion(BigDecimal scorePerQuestion) {
        this.scorePerQuestion = scorePerQuestion;
    }

    public String getRequiredKnowledgeIds() {
        return requiredKnowledgeIds;
    }

    public void setRequiredKnowledgeIds(String requiredKnowledgeIds) {
        this.requiredKnowledgeIds = requiredKnowledgeIds;
    }
}
