package com.example.intelligentexaminationsystem.repository.paper;

import com.example.intelligentexaminationsystem.domain.paper.PaperTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaperTemplateRepository extends JpaRepository<PaperTemplate, Long> {

    List<PaperTemplate> findByCourseId(Long courseId);
}
