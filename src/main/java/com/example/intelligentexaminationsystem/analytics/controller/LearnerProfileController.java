package com.example.intelligentexaminationsystem.analytics.controller;

import com.example.intelligentexaminationsystem.analytics.dto.LatestLearnerRecommendationsResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerAnalysisSnapshotResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerKnowledgeMasteryItemResponse;
import com.example.intelligentexaminationsystem.analytics.dto.LearnerProfileResponse;
import com.example.intelligentexaminationsystem.analytics.service.LearnerProfileQueryService;
import com.example.intelligentexaminationsystem.analytics.service.LearnerRecommendationQueryService;
import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/learner-profiles")
public class LearnerProfileController {

    private final LearnerProfileQueryService learnerProfileQueryService;
    private final LearnerRecommendationQueryService learnerRecommendationQueryService;

    public LearnerProfileController(LearnerProfileQueryService learnerProfileQueryService,
                                    LearnerRecommendationQueryService learnerRecommendationQueryService) {
        this.learnerProfileQueryService = learnerProfileQueryService;
        this.learnerRecommendationQueryService = learnerRecommendationQueryService;
    }

    @GetMapping("/{studentId}")
    public ApiResponse<LearnerProfileResponse> getProfile(@PathVariable Long studentId) {
        return ApiResponse.ok(learnerProfileQueryService.getProfile(studentId));
    }

    @GetMapping("/{studentId}/mastery")
    public ApiResponse<List<LearnerKnowledgeMasteryItemResponse>> getMastery(@PathVariable Long studentId) {
        return ApiResponse.ok(learnerProfileQueryService.getMastery(studentId));
    }

    @GetMapping("/{studentId}/recommendations/latest")
    public ApiResponse<LatestLearnerRecommendationsResponse> getLatestRecommendations(@PathVariable Long studentId) {
        return ApiResponse.ok(learnerRecommendationQueryService.getLatestRecommendations(studentId));
    }

    @GetMapping("/{studentId}/analysis-snapshots")
    public ApiResponse<List<LearnerAnalysisSnapshotResponse>> getAnalysisSnapshots(@PathVariable Long studentId) {
        return ApiResponse.ok(learnerProfileQueryService.getAnalysisSnapshots(studentId));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(exception.getMessage()));
    }
}
