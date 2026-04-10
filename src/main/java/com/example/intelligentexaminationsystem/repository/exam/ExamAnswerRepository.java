package com.example.intelligentexaminationsystem.repository.exam;

import com.example.intelligentexaminationsystem.domain.exam.ExamAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, Long> {

    List<ExamAnswer> findBySessionIdOrderByAnsweredAtAsc(Long sessionId);

    Optional<ExamAnswer> findBySessionIdAndQuestionId(Long sessionId, Long questionId);
}
