package com.example.intelligentexaminationsystem.repository.exam;

import com.example.intelligentexaminationsystem.domain.exam.ExamSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {

    Optional<ExamSession> findByExamIdAndStudentId(Long examId, Long studentId);
}
