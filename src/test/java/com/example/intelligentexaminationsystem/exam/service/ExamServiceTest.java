package com.example.intelligentexaminationsystem.exam.service;

import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaper;
import com.example.intelligentexaminationsystem.exam.dto.CreateExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.ExamDetailResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamListItemResponse;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExamServiceTest {

    private final GeneratedPaperRepository generatedPaperRepository = mock(GeneratedPaperRepository.class);
    private final ExamRepository examRepository = mock(ExamRepository.class);
    private final ExamService examService = new ExamService(generatedPaperRepository, examRepository);

    @Test
    void shouldPersistExamAfterValidatingGeneratedPaperExists() {
        GeneratedPaper generatedPaper = GeneratedPaper.create(
                7L,
                "teacher1",
                new java.math.BigDecimal("100.00"),
                new java.math.BigDecimal("0.9234"),
                3,
                12,
                120,
                "GENERATED");
        generatedPaper.setId(201L);
        when(generatedPaperRepository.findById(201L)).thenReturn(Optional.of(generatedPaper));

        when(examRepository.save(org.mockito.ArgumentMatchers.any(Exam.class))).thenAnswer(invocation -> {
            Exam exam = invocation.getArgument(0);
            exam.setId(88L);
            return exam;
        });

        CreateExamRequest request = new CreateExamRequest(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO");

        Exam result = examService.create(request);

        assertThat(result.getId()).isEqualTo(88L);
        assertThat(result.getGeneratedPaperId()).isEqualTo(201L);
        assertThat(result.getName()).isEqualTo("Database Final Exam");
        assertThat(result.getStatus()).isEqualTo("PUBLISHED");
        assertThat(result.getStartTime()).isEqualTo(LocalDateTime.parse("2026-04-20T09:00:00"));
        assertThat(result.getEndTime()).isEqualTo(LocalDateTime.parse("2026-04-20T11:00:00"));
        assertThat(result.getScoringStrategy()).isEqualTo("AUTO");

        ArgumentCaptor<Exam> examCaptor = ArgumentCaptor.forClass(Exam.class);
        verify(examRepository).save(examCaptor.capture());
        assertThat(examCaptor.getValue().getGeneratedPaperId()).isEqualTo(201L);
        assertThat(examCaptor.getValue().getName()).isEqualTo("Database Final Exam");
    }

    @Test
    void shouldRejectMissingGeneratedPaper() {
        when(generatedPaperRepository.findById(201L)).thenReturn(Optional.empty());

        CreateExamRequest request = new CreateExamRequest(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO");

        assertThatThrownBy(() -> examService.create(request))
                .isInstanceOf(java.util.NoSuchElementException.class)
                .hasMessage("Generated paper not found: 201");
    }

    @Test
    void shouldReturnExamDetailForStudentStartPage() {
        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO");
        exam.setId(88L);
        when(examRepository.findById(88L)).thenReturn(Optional.of(exam));

        GeneratedPaper generatedPaper = GeneratedPaper.create(
                7L,
                "teacher1",
                new java.math.BigDecimal("100.00"),
                new java.math.BigDecimal("0.9234"),
                3,
                12,
                120,
                "GENERATED");
        generatedPaper.setId(201L);
        when(generatedPaperRepository.findById(201L)).thenReturn(Optional.of(generatedPaper));

        ExamDetailResponse response = examService.getDetail(88L);

        assertThat(response.title()).isEqualTo("Database Final Exam");
        assertThat(response.durationMinutes()).isEqualTo(120);
        assertThat(response.generatedPaperId()).isEqualTo(201L);
        assertThat(response.questionCount()).isEqualTo(12);
    }

    @Test
    void shouldReturnPublishedExamList() {
        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO");
        exam.setId(88L);
        when(examRepository.findByStatusIgnoreCaseOrderByStartTimeAscIdAsc("PUBLISHED")).thenReturn(List.of(exam));

        GeneratedPaper generatedPaper = GeneratedPaper.create(
                7L,
                "teacher1",
                new java.math.BigDecimal("100.00"),
                new java.math.BigDecimal("0.9234"),
                3,
                12,
                120,
                "GENERATED");
        generatedPaper.setId(201L);
        when(generatedPaperRepository.findById(201L)).thenReturn(Optional.of(generatedPaper));

        List<ExamListItemResponse> response = examService.listPublished();

        assertThat(response).hasSize(1);
        assertThat(response.get(0).examId()).isEqualTo(88L);
        assertThat(response.get(0).title()).isEqualTo("Database Final Exam");
        assertThat(response.get(0).durationMinutes()).isEqualTo(120);
        assertThat(response.get(0).questionCount()).isEqualTo(12);
    }
}
