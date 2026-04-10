package com.example.intelligentexaminationsystem.repository.paper;

import com.example.intelligentexaminationsystem.domain.paper.PaperGenerationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaperGenerationLogRepository extends JpaRepository<PaperGenerationLog, Long> {

    List<PaperGenerationLog> findTop10ByTemplateIdOrderByIdDesc(Long templateId);
}
