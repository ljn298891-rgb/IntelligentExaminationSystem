package com.example.intelligentexaminationsystem.dashboard.controller;

import com.example.intelligentexaminationsystem.common.api.ApiResponse;
import com.example.intelligentexaminationsystem.dashboard.dto.StudentDashboardSummaryResponse;
import com.example.intelligentexaminationsystem.dashboard.service.StudentDashboardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/student/dashboard")
public class StudentDashboardController {

    private final StudentDashboardService studentDashboardService;

    public StudentDashboardController(StudentDashboardService studentDashboardService) {
        this.studentDashboardService = studentDashboardService;
    }

    @GetMapping("/{studentId}/summary")
    public ApiResponse<StudentDashboardSummaryResponse> getSummary(@PathVariable Long studentId) {
        return ApiResponse.ok(studentDashboardService.getSummary(studentId));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(exception.getMessage()));
    }
}
