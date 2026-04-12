package com.example.intelligentexaminationsystem.repository.exam;

import com.example.intelligentexaminationsystem.domain.exam.Exam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    Optional<Exam> findFirstByGeneratedPaperIdOrderByIdDesc(Long generatedPaperId);

    List<Exam> findByStatusIgnoreCaseOrderByStartTimeAscIdAsc(String status);
}
