package com.example.intelligentexaminationsystem.repository.analytics;

import com.example.intelligentexaminationsystem.domain.analytics.LearnerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LearnerProfileRepository extends JpaRepository<LearnerProfile, Long> {

    Optional<LearnerProfile> findByStudentId(Long studentId);
}
