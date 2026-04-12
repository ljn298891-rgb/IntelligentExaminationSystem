package com.example.intelligentexaminationsystem.domain.question;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "question_option")
public class QuestionOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "option_label", nullable = false, length = 16)
    private String optionLabel;

    @Column(name = "option_content", columnDefinition = "longtext", nullable = false)
    private String optionContent;

    @Column(name = "is_correct", nullable = false)
    private Boolean correct = Boolean.FALSE;

    protected QuestionOption() {
    }

    public static QuestionOption create(Long questionId, String optionLabel, String optionContent, Boolean correct) {
        QuestionOption option = new QuestionOption();
        option.setQuestionId(questionId);
        option.setOptionLabel(optionLabel);
        option.setOptionContent(optionContent);
        option.setCorrect(correct);
        return option;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getOptionLabel() {
        return optionLabel;
    }

    public void setOptionLabel(String optionLabel) {
        this.optionLabel = optionLabel;
    }

    public String getOptionContent() {
        return optionContent;
    }

    public void setOptionContent(String optionContent) {
        this.optionContent = optionContent;
    }

    public Boolean getCorrect() {
        return correct;
    }

    public void setCorrect(Boolean correct) {
        this.correct = correct;
    }

    @PrePersist
    void applyDefaults() {
        if (correct == null) {
            correct = Boolean.FALSE;
        }
    }
}
