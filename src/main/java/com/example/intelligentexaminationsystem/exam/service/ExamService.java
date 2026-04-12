package com.example.intelligentexaminationsystem.exam.service;

import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaper;
import com.example.intelligentexaminationsystem.exam.dto.CreateExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.ExamDetailResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamListItemResponse;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ExamService {

    private final GeneratedPaperRepository generatedPaperRepository;
    private final ExamRepository examRepository;

    public ExamService(GeneratedPaperRepository generatedPaperRepository, ExamRepository examRepository) {
        this.generatedPaperRepository = generatedPaperRepository;
        this.examRepository = examRepository;
    }

    @Transactional
    public Exam create(CreateExamRequest request) {
        generatedPaperRepository.findById(request.generatedPaperId())
                .orElseThrow(() -> new NoSuchElementException("Generated paper not found: " + request.generatedPaperId()));

        Exam exam = Exam.create(
                request.generatedPaperId(),
                request.name(),
                request.status(),
                request.startTime(),
                request.endTime(),
                request.scoringStrategy());
        return examRepository.save(exam);
    }

    public ExamDetailResponse getDetail(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new NoSuchElementException("Exam not found: " + examId));
        GeneratedPaper generatedPaper = generatedPaperRepository.findById(exam.getGeneratedPaperId())
                .orElseThrow(() -> new NoSuchElementException("Generated paper not found: " + exam.getGeneratedPaperId()));

        return new ExamDetailResponse(
                exam.getName(),
                generatedPaper.getDurationMinutes(),
                generatedPaper.getId(),
                generatedPaper.getQuestionCount()
        );
    }

    public List<ExamListItemResponse> listPublished() {
        return examRepository.findByStatusIgnoreCaseOrderByStartTimeAscIdAsc("PUBLISHED").stream()
                .map(this::toListItem)
                .toList();
    }

    private ExamListItemResponse toListItem(Exam exam) {
        GeneratedPaper generatedPaper = generatedPaperRepository.findById(exam.getGeneratedPaperId())
                .orElseThrow(() -> new NoSuchElementException("Generated paper not found: " + exam.getGeneratedPaperId()));

        return new ExamListItemResponse(
                exam.getId(),
                exam.getName(),
                exam.getStatus(),
                exam.getStartTime(),
                exam.getEndTime(),
                generatedPaper.getDurationMinutes(),
                generatedPaper.getQuestionCount()
        );
    }
}
