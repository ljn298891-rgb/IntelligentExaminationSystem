package com.example.intelligentexaminationsystem.repository.paper;

import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaperQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GeneratedPaperQuestionRepository extends JpaRepository<GeneratedPaperQuestion, Long> {

    List<GeneratedPaperQuestion> findByGeneratedPaperIdOrderByDisplayOrderAsc(Long generatedPaperId);
}
