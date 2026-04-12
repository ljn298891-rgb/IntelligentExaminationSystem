package com.example.intelligentexaminationsystem.repository.analytics;

import com.example.intelligentexaminationsystem.domain.analytics.LearnerKnowledgeMastery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearnerKnowledgeMasteryRepository extends JpaRepository<LearnerKnowledgeMastery, Long> {

    Optional<LearnerKnowledgeMastery> findByStudentIdAndKnowledgeId(Long studentId, Long knowledgeId);

    List<LearnerKnowledgeMastery> findByStudentIdOrderByMasteryScoreAsc(Long studentId);

    List<LearnerKnowledgeMastery> findByStudentIdAndWeakTrueOrderByMasteryScoreAsc(Long studentId);
}
