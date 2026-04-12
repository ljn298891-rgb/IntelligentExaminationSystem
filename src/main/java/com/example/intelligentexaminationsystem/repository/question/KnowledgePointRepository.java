package com.example.intelligentexaminationsystem.repository.question;

import com.example.intelligentexaminationsystem.domain.question.KnowledgePoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgePointRepository extends JpaRepository<KnowledgePoint, Long> {

    List<KnowledgePoint> findByCourseId(Long courseId);
}
