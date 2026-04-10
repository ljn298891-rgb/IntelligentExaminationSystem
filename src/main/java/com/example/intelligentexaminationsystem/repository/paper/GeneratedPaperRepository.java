package com.example.intelligentexaminationsystem.repository.paper;

import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaper;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GeneratedPaperRepository extends JpaRepository<GeneratedPaper, Long> {

    Optional<GeneratedPaper> findFirstByTemplateIdOrderByIdDesc(Long templateId);
}
