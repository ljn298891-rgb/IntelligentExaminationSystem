package com.example.intelligentexaminationsystem.dashboard.service;

import com.example.intelligentexaminationsystem.dashboard.dto.StudentDashboardSummaryResponse;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerProfile;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerRecommendation;
import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerProfileRepository;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerRecommendationRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentDashboardService {

    private final ExamRepository examRepository;
    private final LearnerProfileRepository learnerProfileRepository;
    private final LearnerRecommendationRepository learnerRecommendationRepository;

    public StudentDashboardService(ExamRepository examRepository,
                                   LearnerProfileRepository learnerProfileRepository,
                                   LearnerRecommendationRepository learnerRecommendationRepository) {
        this.examRepository = examRepository;
        this.learnerProfileRepository = learnerProfileRepository;
        this.learnerRecommendationRepository = learnerRecommendationRepository;
    }

    public StudentDashboardSummaryResponse getSummary(Long studentId) {
        long availableExamCount = examRepository.findAll().stream()
                .filter(this::isPublishedExam)
                .count();

        StudentDashboardSummaryResponse.LearnerResultSummary latestResult = learnerProfileRepository.findByStudentId(studentId)
                .map(this::toLearnerResultSummary)
                .orElse(null);

        StudentDashboardSummaryResponse.LatestRecommendationSummary latestRecommendation =
                learnerRecommendationRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                        .findFirst()
                        .map(this::toLatestRecommendationSummary)
                        .orElse(null);

        return new StudentDashboardSummaryResponse(
                studentId,
                availableExamCount,
                latestResult,
                latestRecommendation
        );
    }

    private boolean isPublishedExam(Exam exam) {
        return "PUBLISHED".equalsIgnoreCase(exam.getStatus());
    }

    private StudentDashboardSummaryResponse.LearnerResultSummary toLearnerResultSummary(LearnerProfile profile) {
        return new StudentDashboardSummaryResponse.LearnerResultSummary(
                profile.getTotalExamCount(),
                profile.getAvgScore(),
                profile.getLatestScore(),
                profile.getOverallMastery(),
                profile.getWeakKnowledgeCount(),
                profile.getLastAnalyzedAt()
        );
    }

    private StudentDashboardSummaryResponse.LatestRecommendationSummary toLatestRecommendationSummary(LearnerRecommendation recommendation) {
        int recommendationCount = learnerRecommendationRepository.findBySnapshotIdOrderByIdAsc(recommendation.getSnapshotId()).size();
        return new StudentDashboardSummaryResponse.LatestRecommendationSummary(
                recommendation.getSnapshotId(),
                recommendationCount,
                recommendation.getCreatedAt()
        );
    }
}
