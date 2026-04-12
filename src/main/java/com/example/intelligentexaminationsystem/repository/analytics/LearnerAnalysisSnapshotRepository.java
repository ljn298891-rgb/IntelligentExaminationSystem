package com.example.intelligentexaminationsystem.repository.analytics;

import com.example.intelligentexaminationsystem.domain.analytics.LearnerAnalysisSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearnerAnalysisSnapshotRepository extends JpaRepository<LearnerAnalysisSnapshot, Long> {

    Optional<LearnerAnalysisSnapshot> findBySessionId(Long sessionId);

    List<LearnerAnalysisSnapshot> findByStudentIdOrderByGeneratedAtDesc(Long studentId);
}
