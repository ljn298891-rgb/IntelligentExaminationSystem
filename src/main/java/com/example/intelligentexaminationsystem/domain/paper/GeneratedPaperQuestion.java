package com.example.intelligentexaminationsystem.domain.paper;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "generated_paper_question")
public class GeneratedPaperQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generated_paper_id", nullable = false)
    private Long generatedPaperId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal score;

    protected GeneratedPaperQuestion() {
    }

    public static GeneratedPaperQuestion create(Long generatedPaperId,
                                                Long questionId,
                                                Integer displayOrder,
                                                BigDecimal score) {
        GeneratedPaperQuestion generatedPaperQuestion = new GeneratedPaperQuestion();
        generatedPaperQuestion.setGeneratedPaperId(generatedPaperId);
        generatedPaperQuestion.setQuestionId(questionId);
        generatedPaperQuestion.setDisplayOrder(displayOrder);
        generatedPaperQuestion.setScore(score);
        return generatedPaperQuestion;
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

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }
}
