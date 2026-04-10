package com.example.intelligentexaminationsystem.repository.exam;

import com.example.intelligentexaminationsystem.domain.exam.ExamRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExamRecordRepository extends JpaRepository<ExamRecord, Long> {

    Optional<ExamRecord> findBySessionId(Long sessionId);
}
