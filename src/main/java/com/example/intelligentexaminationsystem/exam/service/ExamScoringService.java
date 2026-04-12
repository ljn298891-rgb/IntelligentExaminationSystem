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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class ExamScoringService {

    private static final String SINGLE_CHOICE_TYPE = "SINGLE_CHOICE";

    private final ExamRepository examRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final ExamRecordRepository examRecordRepository;
    private final GeneratedPaperQuestionRepository generatedPaperQuestionRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;

    public ExamScoringService(ExamRepository examRepository,
                              ExamAnswerRepository examAnswerRepository,
                              ExamRecordRepository examRecordRepository,
                              GeneratedPaperQuestionRepository generatedPaperQuestionRepository,
                              QuestionRepository questionRepository,
                              QuestionOptionRepository questionOptionRepository) {
        this.examRepository = examRepository;
        this.examAnswerRepository = examAnswerRepository;
        this.examRecordRepository = examRecordRepository;
        this.generatedPaperQuestionRepository = generatedPaperQuestionRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
    }

    @Transactional
    public ExamSubmissionResponse scoreAndPersist(ExamSession session) {
        Exam exam = examRepository.findById(session.getExamId())
                .orElseThrow(() -> new NoSuchElementException("Exam not found: " + session.getExamId()));

        List<GeneratedPaperQuestion> paperQuestions =
                generatedPaperQuestionRepository.findByGeneratedPaperIdOrderByDisplayOrderAsc(exam.getGeneratedPaperId());
        Map<Long, ExamAnswer> answersByQuestionId = indexAnswers(session.getId());

        BigDecimal objectiveScore = BigDecimal.ZERO;
        for (GeneratedPaperQuestion paperQuestion : paperQuestions) {
            Question question = questionRepository.findById(paperQuestion.getQuestionId())
                    .orElseThrow(() -> new NoSuchElementException("Question not found: " + paperQuestion.getQuestionId()));
            if (!SINGLE_CHOICE_TYPE.equals(question.getType())) {
                continue;
            }

            QuestionOption correctOption = questionOptionRepository.findFirstByQuestionIdAndCorrectTrue(question.getId())
                    .orElse(null);
            ExamAnswer answer = answersByQuestionId.get(question.getId());
            if (correctOption != null && answer != null && answer.getAnswerContent() != null
                    && correctOption.getOptionLabel().equals(answer.getAnswerContent().trim())) {
                objectiveScore = objectiveScore.add(normalizeScore(paperQuestion.getScore()));
            }
        }

        BigDecimal subjectiveScore = BigDecimal.ZERO.setScale(2);
        BigDecimal totalScore = objectiveScore.add(subjectiveScore);
        LocalDateTime submittedAt = LocalDateTime.now();

        ExamRecord examRecord = ExamRecord.create(session.getId(), totalScore, objectiveScore, subjectiveScore, submittedAt);
        examRecordRepository.save(examRecord);

        return new ExamSubmissionResponse(
                session.getId(),
                exam.getId(),
                session.getStudentId(),
                "SUBMITTED",
                totalScore,
                objectiveScore,
                subjectiveScore,
                submittedAt,
                null
        );
    }

    private Map<Long, ExamAnswer> indexAnswers(Long sessionId) {
        Map<Long, ExamAnswer> answersByQuestionId = new HashMap<>();
        for (ExamAnswer answer : examAnswerRepository.findBySessionIdOrderByAnsweredAtAsc(sessionId)) {
            answersByQuestionId.put(answer.getQuestionId(), answer);
        }
        return answersByQuestionId;
    }

    private BigDecimal normalizeScore(BigDecimal score) {
        return score == null ? BigDecimal.ZERO : score;
    }
}
