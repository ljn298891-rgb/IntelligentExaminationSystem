package com.example.intelligentexaminationsystem.repository.question;

import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge;
import com.example.intelligentexaminationsystem.domain.question.QuestionKnowledge.QuestionKnowledgeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface QuestionKnowledgeRepository extends JpaRepository<QuestionKnowledge, QuestionKnowledgeId> {

    List<QuestionKnowledge> findByQuestionId(Long questionId);

    List<QuestionKnowledge> findByQuestionIdIn(Collection<Long> questionIds);
}
