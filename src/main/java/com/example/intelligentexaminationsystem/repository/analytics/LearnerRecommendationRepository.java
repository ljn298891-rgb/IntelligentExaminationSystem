package com.example.intelligentexaminationsystem.repository.analytics;

import com.example.intelligentexaminationsystem.domain.analytics.LearnerRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearnerRecommendationRepository extends JpaRepository<LearnerRecommendation, Long> {

    List<LearnerRecommendation> findBySnapshotIdOrderByIdAsc(Long snapshotId);

    List<LearnerRecommendation> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}
