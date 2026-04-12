package com.example.intelligentexaminationsystem.repository.question;

import com.example.intelligentexaminationsystem.domain.question.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Long> {

    Optional<QuestionOption> findFirstByQuestionIdAndCorrectTrue(Long questionId);

    List<QuestionOption> findByQuestionIdInOrderByQuestionIdAscOptionLabelAsc(Collection<Long> questionIds);
}
