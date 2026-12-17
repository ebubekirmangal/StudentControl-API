package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.AssignmentSubmissionService;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionReviewRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignment-submissions")
@RequiredArgsConstructor
public class AssignmentSubmissionController {

    private final AssignmentSubmissionService assignmentSubmissionService;

    // Öğrenci ödev teslim eder
    @PostMapping("/assignments/{assignmentId}/me")
    @PreAuthorize("hasAuthority('STUDENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentSubmissionResponse submitAssignment(
            @PathVariable Long assignmentId,
            @Valid @RequestBody AssignmentSubmissionCreateRequest request) {

        return assignmentSubmissionService.submitAssignment(assignmentId, request);
    }

    // ID ile teslim getir
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.OK)
    public AssignmentSubmissionResponse getSubmissionById(
            @PathVariable Long id) {

        return assignmentSubmissionService.getSubmissionById(id);
    }

    // Bütün teslimleri getir
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentSubmissionResponse> getAllSubmissions() {

        return assignmentSubmissionService.getAllSubmissions();
    }

    // Öğrencinin teslimlerini getir
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentSubmissionResponse> getSubmissionsByStudentId(
            @PathVariable Long studentId) {

        return assignmentSubmissionService.getSubmissionsByStudentId(studentId);
    }

    // Öğrencinin kendi teslimlerini getir
    @GetMapping("/me")
    @PreAuthorize("hasAuthority('STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentSubmissionResponse> getMySubmissions() {

        return assignmentSubmissionService.getMySubmissions();
    }

    // Ödeve ait teslimleri getir
    @GetMapping("/assignment/{assignmentId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentSubmissionResponse> getSubmissionsByAssignmentId(
            @PathVariable Long assignmentId) {

        return assignmentSubmissionService.getSubmissionsByAssignmentId(assignmentId);
    }

    // Öğrenci teslimini günceller
    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public AssignmentSubmissionResponse updateSubmission(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentSubmissionUpdateRequest request) {

        return assignmentSubmissionService.updateSubmission(id, request);
    }

    // Öğretmen ödevi değerlendirir
    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAnyAuthority('TEACHER', 'ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public AssignmentSubmissionResponse reviewSubmission(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentSubmissionReviewRequest request) {

        return assignmentSubmissionService.reviewSubmission(id, request);
    }
}