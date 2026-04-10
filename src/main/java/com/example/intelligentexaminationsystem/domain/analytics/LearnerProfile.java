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
@Table(name = "learner_profile")
public class LearnerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false, unique = true)
    private Long studentId;

    @Column(name = "total_exam_count", nullable = false)
    private Integer totalExamCount;

    @Column(name = "avg_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal avgScore;

    @Column(name = "latest_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal latestScore;

    @Column(name = "overall_mastery", nullable = false, precision = 5, scale = 2)
    private BigDecimal overallMastery;

    @Column(name = "weak_knowledge_count", nullable = false)
    private Integer weakKnowledgeCount;

    @Column(name = "last_analyzed_at")
    private LocalDateTime lastAnalyzedAt;

    protected LearnerProfile() {
    }

    public static LearnerProfile create(Long studentId,
                                        Integer totalExamCount,
                                        BigDecimal avgScore,
                                        BigDecimal latestScore,
                                        BigDecimal overallMastery,
                                        Integer weakKnowledgeCount,
                                        LocalDateTime lastAnalyzedAt) {
        LearnerProfile learnerProfile = new LearnerProfile();
        learnerProfile.setStudentId(Objects.requireNonNull(studentId, "studentId must not be null"));
        learnerProfile.setTotalExamCount(Objects.requireNonNull(totalExamCount, "totalExamCount must not be null"));
        learnerProfile.setAvgScore(Objects.requireNonNull(avgScore, "avgScore must not be null").setScale(2, RoundingMode.HALF_UP));
        learnerProfile.setLatestScore(Objects.requireNonNull(latestScore, "latestScore must not be null").setScale(2, RoundingMode.HALF_UP));
        learnerProfile.setOverallMastery(Objects.requireNonNull(overallMastery, "overallMastery must not be null").setScale(2, RoundingMode.HALF_UP));
        learnerProfile.setWeakKnowledgeCount(Objects.requireNonNull(weakKnowledgeCount, "weakKnowledgeCount must not be null"));
        learnerProfile.setLastAnalyzedAt(lastAnalyzedAt);
        return learnerProfile;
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

    public Integer getTotalExamCount() {
        return totalExamCount;
    }

    public void setTotalExamCount(Integer totalExamCount) {
        this.totalExamCount = totalExamCount;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }

    public BigDecimal getLatestScore() {
        return latestScore;
    }

    public void setLatestScore(BigDecimal latestScore) {
        this.latestScore = latestScore;
    }

    public BigDecimal getOverallMastery() {
        return overallMastery;
    }

    public void setOverallMastery(BigDecimal overallMastery) {
        this.overallMastery = overallMastery;
    }

    public Integer getWeakKnowledgeCount() {
        return weakKnowledgeCount;
    }

    public void setWeakKnowledgeCount(Integer weakKnowledgeCount) {
        this.weakKnowledgeCount = weakKnowledgeCount;
    }

    public LocalDateTime getLastAnalyzedAt() {
        return lastAnalyzedAt;
    }

    public void setLastAnalyzedAt(LocalDateTime lastAnalyzedAt) {
        this.lastAnalyzedAt = lastAnalyzedAt;
    }
}
