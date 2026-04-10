package com.example.intelligentexaminationsystem.analytics.service;

import com.example.intelligentexaminationsystem.analytics.dto.LearnerAnalysisSnapshotResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerKnowledgeMasteryItemResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerProfileResponse;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerAnalysisSnapshot;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerKnowledgeMastery;
import com.example.intelligentexaminationsystem.domain.analytics.LearnerProfile;
import com.example.intelligentexaminationsystem.domain.question.KnowledgePoint;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerAnalysisSnapshotRepository;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerKnowledgeMasteryRepository;
import com.example.intelligentexaminationsystem.repository.analytics.LearnerProfileRepository;
import com.example.intelligentexaminationsystem.repository.question.KnowledgePointRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class LearnerProfileQueryService {

    private final LearnerProfileRepository learnerProfileRepository;
    private final LearnerKnowledgeMasteryRepository learnerKnowledgeMasteryRepository;
    private final LearnerAnalysisSnapshotRepository learnerAnalysisSnapshotRepository;
    private final KnowledgePointRepository knowledgePointRepository;

    public LearnerProfileQueryService(LearnerProfileRepository learnerProfileRepository,
                                      LearnerKnowledgeMasteryRepository learnerKnowledgeMasteryRepository,
                                      LearnerAnalysisSnapshotRepository learnerAnalysisSnapshotRepository,
                                      KnowledgePointRepository knowledgePointRepository) {
        this.learnerProfileRepository = learnerProfileRepository;
        this.learnerKnowledgeMasteryRepository = learnerKnowledgeMasteryRepository;
        this.learnerAnalysisSnapshotRepository = learnerAnalysisSnapshotRepository;
        this.knowledgePointRepository = knowledgePointRepository;
    }

    public LearnerProfileResponse getProfile(Long studentId) {
        LearnerProfile profile = learnerProfileRepository.findByStudentId(studentId)
                .orElseThrow(() -> new NoSuchElementException("Learner profile not found: " + studentId));
        return new LearnerProfileResponse(
                profile.getStudentId(),
                profile.getTotalExamCount(),
                profile.getAvgScore(),
                profile.getLatestScore(),
                profile.getOverallMastery(),
                profile.getWeakKnowledgeCount(),
                profile.getLastAnalyzedAt()
        );
    }

    public List<LearnerKnowledgeMasteryItemResponse> getMastery(Long studentId) {
        List<LearnerKnowledgeMastery> masteryRows =
                learnerKnowledgeMasteryRepository.findByStudentIdOrderByMasteryScoreAsc(studentId);
        Map<Long, String> knowledgeNames = knowledgePointRepository.findAllById(
                        masteryRows.stream().map(LearnerKnowledgeMastery::getKnowledgeId).toList()
                ).stream()
                .collect(Collectors.toMap(KnowledgePoint::getId, KnowledgePoint::getName));

        return masteryRows.stream()
                .map(mastery -> new LearnerKnowledgeMasteryItemResponse(
                        mastery.getKnowledgeId(),
                        knowledgeNames.getOrDefault(mastery.getKnowledgeId(), "Unknown"),
                        mastery.getAttemptCount(),
                        mastery.getMasteryScore(),
                        mastery.getWeak(),
                        mastery.getLastAnalyzedAt()
                ))
                .toList();
    }

    public List<LearnerAnalysisSnapshotResponse> getAnalysisSnapshots(Long studentId) {
        return learnerAnalysisSnapshotRepository.findByStudentIdOrderByGeneratedAtDesc(studentId).stream()
                .map(snapshot -> new LearnerAnalysisSnapshotResponse(
                        snapshot.getId(),
                        snapshot.getTotalScore(),
                        snapshot.getOverallMastery(),
                        snapshot.getWeakKnowledgeCount(),
                        snapshot.getGeneratedAt()
                ))
                .toList();
    }
}
