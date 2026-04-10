package com.example.intelligentexaminationsystem.domain.exam;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "exam_record")
public class ExamRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    @Column(name = "total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "objective_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal objectiveScore;

    @Column(name = "subjective_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal subjectiveScore;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    protected ExamRecord() {
    }

    public static ExamRecord create(Long sessionId,
                                    BigDecimal totalScore,
                                    BigDecimal objectiveScore,
                                    BigDecimal subjectiveScore,
                                    LocalDateTime submittedAt) {
        ExamRecord examRecord = new ExamRecord();
        examRecord.setSessionId(sessionId);
        examRecord.setTotalScore(totalScore);
        examRecord.setObjectiveScore(objectiveScore);
        examRecord.setSubjectiveScore(subjectiveScore);
        examRecord.setSubmittedAt(submittedAt);
        return examRecord;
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

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public BigDecimal getObjectiveScore() {
        return objectiveScore;
    }

    public void setObjectiveScore(BigDecimal objectiveScore) {
        this.objectiveScore = objectiveScore;
    }

    public BigDecimal getSubjectiveScore() {
        return subjectiveScore;
    }

    public void setSubjectiveScore(BigDecimal subjectiveScore) {
        this.subjectiveScore = subjectiveScore;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}
