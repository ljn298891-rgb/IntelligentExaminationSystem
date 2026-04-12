package com.example.intelligentexaminationsystem.exam.controller;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import com.example.intelligentexaminationsystem.domain.exam.Exam;
import com.example.intelligentexaminationsystem.exam.dto.CreateExamRequest;
import com.example.intelligentexaminationsystem.exam.dto.ExamDetailResponse;
import com.example.intelligentexaminationsystem.exam.dto.ExamListItemResponse;
import com.example.intelligentexaminationsystem.exam.service.ExamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @PostMapping
    public ApiResponse<Exam> create(@Valid @RequestBody CreateExamRequest request) {
        return ApiResponse.ok(examService.create(request));
    }

    @GetMapping("/{examId}")
    public ApiResponse<ExamDetailResponse> getDetail(@PathVariable Long examId) {
        return ApiResponse.ok(examService.getDetail(examId));
    }

    @GetMapping
    public ApiResponse<List<ExamListItemResponse>> list(@RequestParam(required = false) String status) {
        if ("PUBLISHED".equalsIgnoreCase(status)) {
            return ApiResponse.ok(examService.listPublished());
        }
        return ApiResponse.ok(List.of());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(exception.getMessage()));
    }
}
