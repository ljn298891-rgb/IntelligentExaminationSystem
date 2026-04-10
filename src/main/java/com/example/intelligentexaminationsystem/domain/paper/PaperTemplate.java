package com.example.intelligentexaminationsystem.domain.paper;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "paper_template")
public class PaperTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "target_difficulty", nullable = false, precision = 5, scale = 2)
    private BigDecimal targetDifficulty;

    @Column(name = "total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false, length = 32)
    private String status;

    protected PaperTemplate() {
    }

    public static PaperTemplate create(String name,
                                       Long courseId,
                                       BigDecimal targetDifficulty,
                                       BigDecimal totalScore,
                                       Integer durationMinutes,
                                       String status) {
        PaperTemplate paperTemplate = new PaperTemplate();
        paperTemplate.setName(name);
        paperTemplate.setCourseId(courseId);
        paperTemplate.setTargetDifficulty(targetDifficulty);
        paperTemplate.setTotalScore(totalScore);
        paperTemplate.setDurationMinutes(durationMinutes);
        paperTemplate.setStatus(status);
        return paperTemplate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public BigDecimal getTargetDifficulty() {
        return targetDifficulty;
    }

    public void setTargetDifficulty(BigDecimal targetDifficulty) {
        this.targetDifficulty = targetDifficulty;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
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
