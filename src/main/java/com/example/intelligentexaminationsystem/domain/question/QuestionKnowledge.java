package com.example.intelligentexaminationsystem.domain.question;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Entity
@Table(name = "question_knowledge")
@IdClass(QuestionKnowledge.QuestionKnowledgeId.class)
public class QuestionKnowledge {

    @Id
    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Id
    @Column(name = "knowledge_id", nullable = false)
    private Long knowledgeId;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;

    protected QuestionKnowledge() {
    }

    public static QuestionKnowledge create(Long questionId, Long knowledgeId, BigDecimal weight) {
        QuestionKnowledge questionKnowledge = new QuestionKnowledge();
        questionKnowledge.setQuestionId(questionId);
        questionKnowledge.setKnowledgeId(knowledgeId);
        questionKnowledge.setWeight(weight.setScale(2, RoundingMode.HALF_UP));
        return questionKnowledge;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Long getKnowledgeId() {
        return knowledgeId;
    }

    public void setKnowledgeId(Long knowledgeId) {
        this.knowledgeId = knowledgeId;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public static class QuestionKnowledgeId implements Serializable {

        private Long questionId;
        private Long knowledgeId;

        public QuestionKnowledgeId() {
        }

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public Long getKnowledgeId() {
            return knowledgeId;
        }

        public void setKnowledgeId(Long knowledgeId) {
            this.knowledgeId = knowledgeId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            QuestionKnowledgeId that = (QuestionKnowledgeId) o;
            return Objects.equals(questionId, that.questionId) && Objects.equals(knowledgeId, that.knowledgeId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(questionId, knowledgeId);
        }
    }
}
