package com.example.intelligentexaminationsystem.exam.service;

import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.domain.exam.ExamAnswer;
import com.example.intelligentexaminationsystem.domain.exam.ExamRecord;
import com.example.intelligentexaminationsystem.domain.exam.ExamSession;
import com.example.intelligentexaminationsystem.domain.paper.GeneratedPaperQuestion;
import com.example.intelligentexaminationsystem.domain.question.Question;
import com.example.intelligentexaminationsystem.domain.question.QuestionOption;
import com.example.intelligentexaminationsystem.exam.dto.ExamSubmissionResponse;
import com.example.intelligentexaminationsystem.repository.exam.ExamAnswerRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRecordRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperQuestionRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionOptionRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class ExamScoringServiceTest {

    private final ExamRepository examRepository = mock(ExamRepository.class);
    private final ExamAnswerRepository examAnswerRepository = mock(ExamAnswerRepository.class);
    private final ExamRecordRepository examRecordRepository = mock(ExamRecordRepository.class);
    private final GeneratedPaperQuestionRepository generatedPaperQuestionRepository = mock(GeneratedPaperQuestionRepository.class);
    private final QuestionRepository questionRepository = mock(QuestionRepository.class);
    private final QuestionOptionRepository questionOptionRepository = mock(QuestionOptionRepository.class);
    private final ExamScoringService examScoringService = new ExamScoringService(
            examRepository,
            examAnswerRepository,
            examRecordRepository,
            generatedPaperQuestionRepository,
            questionRepository,
            questionOptionRepository
    );

    @Test
    void shouldScoreObjectiveSingleChoiceAnswersByExactOptionLabelAndPersistExamRecord() {
        Exam exam = Exam.create(
                201L,
                "Database Final Exam",
                "PUBLISHED",
                LocalDateTime.parse("2026-04-20T09:00:00"),
                LocalDateTime.parse("2026-04-20T11:00:00"),
                "AUTO"
        );
        exam.setId(88L);

        ExamSession session = ExamSession.create(
                88L,
                7L,
                "SUBMITTED",
                LocalDateTime.parse("2026-04-20T09:15:00"),
                LocalDateTime.parse("2026-04-20T10:45:00"),
                5400
        );
        session.setId(301L);

        Question firstQuestion = Question.create(
                10L,
                "SINGLE_CHOICE",
                "Which SQL keyword filters rows?",
                "EASY",
                "PUBLISHED",
                BigDecimal.valueOf(5),
                null
        );
        firstQuestion.setId(9001L);

        Question secondQuestion = Question.create(
                10L,
                "SINGLE_CHOICE",
                "Which SQL keyword sorts rows?",
                "EASY",
                "PUBLISHED",
                BigDecimal.valueOf(3),
                null
        );
        secondQuestion.setId(9002L);

        GeneratedPaperQuestion firstPaperQuestion = GeneratedPaperQuestion.create(201L, 9001L, 1, BigDecimal.valueOf(5));
        GeneratedPaperQuestion secondPaperQuestion = GeneratedPaperQuestion.create(201L, 9002L, 2, BigDecimal.valueOf(3));

        ExamAnswer firstAnswer = ExamAnswer.create(301L, 9001L, "B", null, LocalDateTime.parse("2026-04-20T09:20:00"));
        ExamAnswer secondAnswer = ExamAnswer.create(301L, 9002L, "C", null, LocalDateTime.parse("2026-04-20T09:25:00"));

        QuestionOption firstCorrectOption = mock(QuestionOption.class);
        when(firstCorrectOption.getQuestionId()).thenReturn(9001L);
        when(firstCorrectOption.getOptionLabel()).thenReturn("B");
        when(firstCorrectOption.getCorrect()).thenReturn(Boolean.TRUE);

        QuestionOption secondCorrectOption = mock(QuestionOption.class);
        when(secondCorrectOption.getQuestionId()).thenReturn(9002L);
        when(secondCorrectOption.getOptionLabel()).thenReturn("D");
        when(secondCorrectOption.getCorrect()).thenReturn(Boolean.TRUE);

        when(examRepository.findById(88L)).thenReturn(Optional.of(exam));
        when(examAnswerRepository.findBySessionIdOrderByAnsweredAtAsc(301L)).thenReturn(List.of(firstAnswer, secondAnswer));
        when(generatedPaperQuestionRepository.findByGeneratedPaperIdOrderByDisplayOrderAsc(201L))
                .thenReturn(List.of(firstPaperQuestion, secondPaperQuestion));
        when(questionRepository.findById(9001L)).thenReturn(Optional.of(firstQuestion));
        when(questionRepository.findById(9002L)).thenReturn(Optional.of(secondQuestion));
        when(questionOptionRepository.findFirstByQuestionIdAndCorrectTrue(9001L)).thenReturn(Optional.of(firstCorrectOption));
        when(questionOptionRepository.findFirstByQuestionIdAndCorrectTrue(9002L)).thenReturn(Optional.of(secondCorrectOption));
        when(examRecordRepository.save(any(ExamRecord.class))).thenAnswer(invocation -> {
            ExamRecord record = invocation.getArgument(0);
            record.setId(991L);
            return record;
        });

        ExamSubmissionResponse response = examScoringService.scoreAndPersist(session);

        assertThat(response.sessionId()).isEqualTo(301L);
        assertThat(response.examId()).isEqualTo(88L);
        assertThat(response.studentId()).isEqualTo(7L);
        assertThat(response.status()).isEqualTo("SUBMITTED");
        assertThat(response.objectiveScore()).isEqualByComparingTo("5.00");
        assertThat(response.subjectiveScore()).isEqualByComparingTo("0.00");
        assertThat(response.totalScore()).isEqualByComparingTo("5.00");
        assertThat(response.submittedAt()).isNotNull();

        ArgumentCaptor<ExamRecord> recordCaptor = ArgumentCaptor.forClass(ExamRecord.class);
        verify(examRecordRepository).save(recordCaptor.capture());
        assertThat(recordCaptor.getValue().getSessionId()).isEqualTo(301L);
        assertThat(recordCaptor.getValue().getObjectiveScore()).isEqualByComparingTo("5.00");
        assertThat(recordCaptor.getValue().getSubjectiveScore()).isEqualByComparingTo("0.00");
        assertThat(recordCaptor.getValue().getTotalScore()).isEqualByComparingTo("5.00");
        assertThat(recordCaptor.getValue().getSubmittedAt()).isNotNull();
    }
}
