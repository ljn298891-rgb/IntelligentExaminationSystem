package com.example.intelligentexaminationsystem.repository.paper;

import com.example.intelligentexaminationsystem.domain.paper.PaperTemplateRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaperTemplateRuleRepository extends JpaRepository<PaperTemplateRule, Long> {

    List<PaperTemplateRule> findByTemplateId(Long templateId);
}
