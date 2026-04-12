package com.example.intelligentexaminationsystem.domain.question;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(nullable = false, length = 32)
    private String type;

    @Column(columnDefinition = "longtext", nullable = false)
    private String stem;

    @Column(nullable = false, length = 32)
    private String difficulty;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal score;

    @Column(precision = 5, scale = 2)
    private BigDecimal discrimination;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "exposure_count", nullable = false)
    private Integer exposureCount = 0;

    protected Question() {
    }

    public static Question create(Long courseId,
                                  String type,
                                  String stem,
                                  String difficulty,
                                  String status,
                                  BigDecimal score,
                                  BigDecimal discrimination) {
        Question question = new Question();
        question.setCourseId(courseId);
        question.setType(type);
        question.setStem(stem);
        question.setDifficulty(difficulty);
        question.setStatus(status);
        question.setScore(score);
        question.setDiscrimination(discrimination);
        return question;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStem() {
        return stem;
    }

    public void setStem(String stem) {
        this.stem = stem;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getDiscrimination() {
        return discrimination;
    }

    public void setDiscrimination(BigDecimal discrimination) {
        this.discrimination = discrimination;
    }

    public Integer getExposureCount() {
        return exposureCount;
    }

    public void setExposureCount(Integer exposureCount) {
        this.exposureCount = exposureCount;
    }

    @PrePersist
    void applyDefaults() {
        if (exposureCount == null) {
            exposureCount = 0;
        }
    }
}
