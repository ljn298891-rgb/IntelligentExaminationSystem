package com.example.intelligentexaminationsystem.dashboard.service;

import com.example.intelligentexaminationsystem.dashboard.dto.AdminDashboardSummaryResponse;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerProfile;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerProfileRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperRepository;
import com.example.intelligentexaminationsystem.repository.paper.PaperTemplateRepository;
import com.example.intelligentexaminationsystem.repository.question.KnowledgePointRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;

@Service
public class AdminDashboardService {

    private final KnowledgePointRepository knowledgePointRepository;
    private final QuestionRepository questionRepository;
    private final PaperTemplateRepository paperTemplateRepository;
    private final GeneratedPaperRepository generatedPaperRepository;
    private final ExamRepository examRepository;
    private final LearnerProfileRepository learnerProfileRepository;

    public AdminDashboardService(KnowledgePointRepository knowledgePointRepository,
                                 QuestionRepository questionRepository,
                                 PaperTemplateRepository paperTemplateRepository,
                                 GeneratedPaperRepository generatedPaperRepository,
                                 ExamRepository examRepository,
                                 LearnerProfileRepository learnerProfileRepository) {
        this.knowledgePointRepository = knowledgePointRepository;
        this.questionRepository = questionRepository;
        this.paperTemplateRepository = paperTemplateRepository;
        this.generatedPaperRepository = generatedPaperRepository;
        this.examRepository = examRepository;
        this.learnerProfileRepository = learnerProfileRepository;
    }

    public AdminDashboardSummaryResponse getSummary() {
        long knowledgePointCount = knowledgePointRepository.count();
        long questionCount = questionRepository.count();
        long templateCount = paperTemplateRepository.count();
        long generatedPaperCount = generatedPaperRepository.count();
        long examCount = examRepository.count();

        AdminDashboardSummaryResponse.LearnerProfileSummary latestLearnerProfile = learnerProfileRepository.findAll().stream()
                .max(Comparator.comparing(LearnerProfile::getLastAnalyzedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(LearnerProfile::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toLearnerProfileSummary)
                .orElse(null);

        return new AdminDashboardSummaryResponse(
                knowledgePointCount,
                questionCount,
                templateCount,
                generatedPaperCount,
                examCount,
                latestLearnerProfile
        );
    }

    private AdminDashboardSummaryResponse.LearnerProfileSummary toLearnerProfileSummary(LearnerProfile profile) {
        return new AdminDashboardSummaryResponse.LearnerProfileSummary(
                profile.getStudentId(),
                profile.getTotalExamCount(),
                profile.getAvgScore(),
                profile.getLatestScore(),
                profile.getOverallMastery(),
                profile.getWeakKnowledgeCount(),
                profile.getLastAnalyzedAt()
        );
    }
}
