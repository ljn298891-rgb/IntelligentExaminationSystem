package com.example.intelligentexaminationsystem.domain.exam;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "exam")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generated_paper_id", nullable = false)
    private Long generatedPaperId;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "scoring_strategy", nullable = false, length = 32)
    private String scoringStrategy;

    protected Exam() {
    }

    public static Exam create(Long generatedPaperId,
                              String name,
                              String status,
                              LocalDateTime startTime,
                              LocalDateTime endTime,
                              String scoringStrategy) {
        Exam exam = new Exam();
        exam.setGeneratedPaperId(generatedPaperId);
        exam.setName(name);
        exam.setStatus(status);
        exam.setStartTime(startTime);
        exam.setEndTime(endTime);
        exam.setScoringStrategy(scoringStrategy);
        return exam;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGeneratedPaperId() {
        return generatedPaperId;
    }

    public void setGeneratedPaperId(Long generatedPaperId) {
        this.generatedPaperId = generatedPaperId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getScoringStrategy() {
        return scoringStrategy;
    }

    public void setScoringStrategy(String scoringStrategy) {
        this.scoringStrategy = scoringStrategy;
    }
}
