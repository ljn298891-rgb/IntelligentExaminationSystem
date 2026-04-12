package com.example.intelligentexaminationsystem.exam.controller;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionDetailResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSessionResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamSubmissionResponse;
import com.example.intelligentexaminationsystem.exam.dto.SaveAnswerRequest;
import com.example.intelligentexaminationsystem.exam.dto.SubmitExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.StartExamRequest;
import com.example.intelligentexaminationsystem.exam.service.ExamSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/exam-sessions")
public class ExamSessionController {

    private final ExamSessionService examSessionService;

    public ExamSessionController(ExamSessionService examSessionService) {
        this.examSessionService = examSessionService;
    }

    @PostMapping("/start")
    public ApiResponse<ExamSessionResponse> start(@Valid @RequestBody StartExamRequest request) {
        return ApiResponse.ok(examSessionService.start(request));
    }

    @GetMapping("/{sessionId}")
    public ApiResponse<ExamSessionDetailResponse> getDetail(@PathVariable Long sessionId) {
        return ApiResponse.ok(examSessionService.getDetail(sessionId));
    }

    @PostMapping("/{sessionId}/answers")
    public ApiResponse<Map<String, Long>> saveAnswer(@PathVariable Long sessionId,
                                                     @Valid @RequestBody SaveAnswerRequest request) {
        examSessionService.saveAnswer(sessionId, request);
        return ApiResponse.ok(Map.of(
                "sessionId", sessionId,
                "questionId", request.questionId()
        ));
    }

    @PostMapping("/{sessionId}/submit")
    public ApiResponse<ExamSubmissionResponse> submit(@PathVariable Long sessionId,
                                                      @Valid @RequestBody SubmitExamRequest request) {
        return ApiResponse.ok(examSessionService.submit(sessionId, request));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(exception.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.fail(exception.getMessage()));
    }
}
