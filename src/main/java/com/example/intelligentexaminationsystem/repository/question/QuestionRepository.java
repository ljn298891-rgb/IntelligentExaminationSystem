package com.example.intelligentexaminationsystem.repository.question;

import com.example.intelligentexaminationsystem.domain.question.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByCourseId(Long courseId);
}
