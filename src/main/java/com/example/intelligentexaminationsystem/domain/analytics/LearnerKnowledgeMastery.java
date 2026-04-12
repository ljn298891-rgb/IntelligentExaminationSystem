package com.example.intelligentexaminationsystem.domain.analytics;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "learner_knowledge_mastery")
public class LearnerKnowledgeMastery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "knowledge_id", nullable = false)
    private Long knowledgeId;

    @Column(name = "mastery_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal masteryScore;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount;

    @Column(name = "last_session_id", nullable = false)
    private Long lastSessionId;

    @Column(name = "weighted_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal weightedScore;

    @Column(name = "weighted_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal weightedTotal;

    @Column(name = "is_weak", nullable = false)
    private Boolean weak;

    @Column(name = "last_analyzed_at")
    private LocalDateTime lastAnalyzedAt;

    protected LearnerKnowledgeMastery() {
    }

    public static LearnerKnowledgeMastery create(Long studentId,
                                                 Long knowledgeId,
                                                 BigDecimal masteryScore,
                                                 Integer attemptCount,
                                                 Long lastSessionId,
                                                 BigDecimal weightedScore,
                                                 BigDecimal weightedTotal,
                                                 Boolean weak,
                                                 LocalDateTime lastAnalyzedAt) {
        LearnerKnowledgeMastery learnerKnowledgeMastery = new LearnerKnowledgeMastery();
        learnerKnowledgeMastery.setStudentId(Objects.requireNonNull(studentId, "studentId must not be null"));
        learnerKnowledgeMastery.setKnowledgeId(Objects.requireNonNull(knowledgeId, "knowledgeId must not be null"));
        learnerKnowledgeMastery.setMasteryScore(Objects.requireNonNull(masteryScore, "masteryScore must not be null").setScale(2, RoundingMode.HALF_UP));
        learnerKnowledgeMastery.setAttemptCount(Objects.requireNonNull(attemptCount, "attemptCount must not be null"));
        learnerKnowledgeMastery.setLastSessionId(Objects.requireNonNull(lastSessionId, "lastSessionId must not be null"));
        learnerKnowledgeMastery.setWeightedScore(Objects.requireNonNull(weightedScore, "weightedScore must not be null").setScale(2, RoundingMode.HALF_UP));
        learnerKnowledgeMastery.setWeightedTotal(Objects.requireNonNull(weightedTotal, "weightedTotal must not be null").setScale(2, RoundingMode.HALF_UP));
        learnerKnowledgeMastery.setWeak(Objects.requireNonNull(weak, "weak must not be null"));
        learnerKnowledgeMastery.setLastAnalyzedAt(lastAnalyzedAt);
        return learnerKnowledgeMastery;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getKnowledgeId() {
        return knowledgeId;
    }

    public void setKnowledgeId(Long knowledgeId) {
        this.knowledgeId = knowledgeId;
    }

    public BigDecimal getMasteryScore() {
        return masteryScore;
    }

    public void setMasteryScore(BigDecimal masteryScore) {
        this.masteryScore = masteryScore;
    }

    public Integer getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(Integer attemptCount) {
        this.attemptCount = attemptCount;
    }

    public Long getLastSessionId() {
        return lastSessionId;
    }

    public void setLastSessionId(Long lastSessionId) {
        this.lastSessionId = lastSessionId;
    }

    public BigDecimal getWeightedScore() {
        return weightedScore;
    }

    public void setWeightedScore(BigDecimal weightedScore) {
        this.weightedScore = weightedScore;
    }

    public BigDecimal getWeightedTotal() {
        return weightedTotal;
    }

    public void setWeightedTotal(BigDecimal weightedTotal) {
        this.weightedTotal = weightedTotal;
    }

    public Boolean getWeak() {
        return weak;
    }

    public void setWeak(Boolean weak) {
        this.weak = weak;
    }

    public LocalDateTime getLastAnalyzedAt() {
        return lastAnalyzedAt;
    }

    public void setLastAnalyzedAt(LocalDateTime lastAnalyzedAt) {
        this.lastAnalyzedAt = lastAnalyzedAt;
    }
}
