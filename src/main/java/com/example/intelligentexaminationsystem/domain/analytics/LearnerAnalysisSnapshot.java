package com.example.intelligentexaminationsystem.domain.analytics;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "learner_analysis_snapshot")
public class LearnerAnalysisSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false, unique = true)
    private Long sessionId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "exam_record_id", nullable = false)
    private Long examRecordId;

    @Column(name = "total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "overall_mastery", nullable = false, precision = 5, scale = 2)
    private BigDecimal overallMastery;

    @Column(name = "weak_knowledge_count", nullable = false)
    private Integer weakKnowledgeCount;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    protected LearnerAnalysisSnapshot() {
    }

    public static LearnerAnalysisSnapshot create(Long sessionId,
                                                 Long studentId,
                                                 Long examRecordId,
                                                 BigDecimal totalScore,
                                                 BigDecimal overallMastery,
                                                 Integer weakKnowledgeCount,
                                                 LocalDateTime generatedAt) {
        LearnerAnalysisSnapshot learnerAnalysisSnapshot = new LearnerAnalysisSnapshot();
        learnerAnalysisSnapshot.setSessionId(Objects.requireNonNull(sessionId, "sessionId must not be null"));
        learnerAnalysisSnapshot.setStudentId(Objects.requireNonNull(studentId, "studentId must not be null"));
        learnerAnalysisSnapshot.setExamRecordId(Objects.requireNonNull(examRecordId, "examRecordId must not be null"));
        learnerAnalysisSnapshot.setTotalScore(Objects.requireNonNull(totalScore, "totalScore must not be null"));
        learnerAnalysisSnapshot.setOverallMastery(Objects.requireNonNull(overallMastery, "overallMastery must not be null"));
        learnerAnalysisSnapshot.setWeakKnowledgeCount(Objects.requireNonNull(weakKnowledgeCount, "weakKnowledgeCount must not be null"));
        learnerAnalysisSnapshot.setGeneratedAt(Objects.requireNonNull(generatedAt, "generatedAt must not be null"));
        return learnerAnalysisSnapshot;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getExamRecordId() {
        return examRecordId;
    }

    public void setExamRecordId(Long examRecordId) {
        this.examRecordId = examRecordId;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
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

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
