package com.example.intelligentexaminationsystem.domain.paper;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "generated_paper")
public class GeneratedPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_id", nullable = false)
    private Long templateId;

    @Column(name = "generated_by", length = 128)
    private String generatedBy;

    @Column(name = "total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "fitness_score", precision = 10, scale = 4)
    private BigDecimal fitnessScore;

    @Column(name = "generation_count", nullable = false)
    private Integer generationCount = 0;

    @Column(name = "question_count", nullable = false)
    private Integer questionCount = 0;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false, length = 32)
    private String status;

    protected GeneratedPaper() {
    }

    public static GeneratedPaper create(Long templateId,
                                        String generatedBy,
                                        BigDecimal totalScore,
                                        BigDecimal fitnessScore,
                                        Integer generationCount,
                                        Integer questionCount,
                                        Integer durationMinutes,
                                        String status) {
        GeneratedPaper generatedPaper = new GeneratedPaper();
        generatedPaper.setTemplateId(templateId);
        generatedPaper.setGeneratedBy(generatedBy);
        generatedPaper.setTotalScore(totalScore);
        generatedPaper.setFitnessScore(fitnessScore);
        generatedPaper.setGenerationCount(generationCount);
        generatedPaper.setQuestionCount(questionCount);
        generatedPaper.setDurationMinutes(durationMinutes);
        generatedPaper.setStatus(status);
        return generatedPaper;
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

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getFitnessScore() {
        return fitnessScore;
    }

    public void setFitnessScore(BigDecimal fitnessScore) {
        this.fitnessScore = fitnessScore;
    }

    public Integer getGenerationCount() {
        return generationCount;
    }

    public void setGenerationCount(Integer generationCount) {
        this.generationCount = generationCount;
    }

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
