package com.example.intelligentexaminationsystem.domain.analytics;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "learner_recommendation")
public class LearnerRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "snapshot_id", nullable = false)
    private Long snapshotId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "knowledge_id", nullable = false)
    private Long knowledgeId;

    @Column(name = "question_ids_json", columnDefinition = "longtext", nullable = false)
    private String questionIdsJson;

    @Column(name = "recommendation_type", nullable = false, length = 64)
    private String recommendationType;

    @Column(name = "reason_text", columnDefinition = "longtext", nullable = false)
    private String reasonText;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "strategy_code", nullable = false, length = 64)
    private String strategyCode;

    @Column(name = "strategy_version", nullable = false, length = 32)
    private String strategyVersion;

    @Column(name = "target_mastery_band", nullable = false, length = 32)
    private String targetMasteryBand;

    @Column(name = "difficulty_policy", nullable = false, length = 64)
    private String difficultyPolicy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected LearnerRecommendation() {
    }

    public static LearnerRecommendation create(Long snapshotId,
                                                Long studentId,
                                                Long knowledgeId,
                                                String questionIdsJson,
                                                String recommendationType,
                                                String reasonText,
                                                String status,
                                                String strategyCode,
                                                String strategyVersion,
                                                String targetMasteryBand,
                                                String difficultyPolicy,
                                                LocalDateTime createdAt) {
        LearnerRecommendation learnerRecommendation = new LearnerRecommendation();
        learnerRecommendation.setSnapshotId(Objects.requireNonNull(snapshotId, "snapshotId must not be null"));
        learnerRecommendation.setStudentId(Objects.requireNonNull(studentId, "studentId must not be null"));
        learnerRecommendation.setKnowledgeId(Objects.requireNonNull(knowledgeId, "knowledgeId must not be null"));
        learnerRecommendation.setQuestionIdsJson(Objects.requireNonNull(questionIdsJson, "questionIdsJson must not be null"));
        learnerRecommendation.setRecommendationType(Objects.requireNonNull(recommendationType, "recommendationType must not be null"));
        learnerRecommendation.setReasonText(Objects.requireNonNull(reasonText, "reasonText must not be null"));
        learnerRecommendation.setStatus(Objects.requireNonNull(status, "status must not be null"));
        learnerRecommendation.setStrategyCode(Objects.requireNonNull(strategyCode, "strategyCode must not be null"));
        learnerRecommendation.setStrategyVersion(Objects.requireNonNull(strategyVersion, "strategyVersion must not be null"));
        learnerRecommendation.setTargetMasteryBand(Objects.requireNonNull(targetMasteryBand, "targetMasteryBand must not be null"));
        learnerRecommendation.setDifficultyPolicy(Objects.requireNonNull(difficultyPolicy, "difficultyPolicy must not be null"));
        learnerRecommendation.setCreatedAt(Objects.requireNonNull(createdAt, "createdAt must not be null"));
        return learnerRecommendation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSnapshotId() {
        return snapshotId;
    }

    public void setSnapshotId(Long snapshotId) {
        this.snapshotId = snapshotId;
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

    public String getQuestionIdsJson() {
        return questionIdsJson;
    }

    public void setQuestionIdsJson(String questionIdsJson) {
        this.questionIdsJson = questionIdsJson;
    }

    public String getRecommendationType() {
        return recommendationType;
    }

    public void setRecommendationType(String recommendationType) {
        this.recommendationType = recommendationType;
    }

    public String getReasonText() {
        return reasonText;
    }

    public void setReasonText(String reasonText) {
        this.reasonText = reasonText;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStrategyCode() {
        return strategyCode;
    }

    public void setStrategyCode(String strategyCode) {
        this.strategyCode = strategyCode;
    }

    public String getStrategyVersion() {
        return strategyVersion;
    }

    public void setStrategyVersion(String strategyVersion) {
        this.strategyVersion = strategyVersion;
    }

    public String getTargetMasteryBand() {
        return targetMasteryBand;
    }

    public void setTargetMasteryBand(String targetMasteryBand) {
        this.targetMasteryBand = targetMasteryBand;
    }

    public String getDifficultyPolicy() {
        return difficultyPolicy;
    }

    public void setDifficultyPolicy(String difficultyPolicy) {
        this.difficultyPolicy = difficultyPolicy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
