package com.example.intelligentexaminationsystem.dashboard.service;

import com.example.intelligentexaminationsystem.dashboard.dto.AdminDashboardSummaryResponse;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerProfile;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerProfileRepository;
import com.example.intelligentexaminationsystem.repository.exam.ExamRepository;
import com.example.intelligentexaminationsystem.repository.paper.GeneratedPaperRepository;
import com.example.intelligentexaminationsystem.repository.question.QuestionRepository;
import com.example.intelligentexaminationsystem.repository.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final ExamRepository examRepository;
    private final GeneratedPaperRepository generatedPaperRepository;
    private final QuestionRepository questionRepository;
    private final LearnerProfileRepository learnerProfileRepository;

    public AdminDashboardService(UserRepository userRepository,
                                 ExamRepository examRepository,
                                 GeneratedPaperRepository generatedPaperRepository,
                                 QuestionRepository questionRepository,
                                 LearnerProfileRepository learnerProfileRepository) {
        this.userRepository = userRepository;
        this.examRepository = examRepository;
        this.generatedPaperRepository = generatedPaperRepository;
        this.questionRepository = questionRepository;
        this.learnerProfileRepository = learnerProfileRepository;
    }

    public AdminDashboardSummaryResponse getSummary() {
        long userCount = userRepository.count();
        long teacherCount = userRepository.findAll().stream()
                .filter(user -> "teacher".equalsIgnoreCase(user.getRoleType()))
                .count();
        long studentCount = userRepository.findAll().stream()
                .filter(user -> "student".equalsIgnoreCase(user.getRoleType()))
                .count();
        long examCount = examRepository.count();
        long generatedPaperCount = generatedPaperRepository.count();
        long questionCount = questionRepository.count();
        long learnerProfileCount = learnerProfileRepository.count();

        AdminDashboardSummaryResponse.LearnerProfileSummary latestLearnerProfile = learnerProfileRepository.findAll().stream()
                .max(Comparator.comparing(LearnerProfile::getLastAnalyzedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(LearnerProfile::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toLearnerProfileSummary)
                .orElse(null);

        return new AdminDashboardSummaryResponse(
                userCount,
                teacherCount,
                studentCount,
                examCount,
                generatedPaperCount,
                questionCount,
                learnerProfileCount,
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
