package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.AssignmentSubmissionService;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionResponse;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionReviewRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignment-submission")
@RequiredArgsConstructor
public class AssignmentSubmissionController {

    private final AssignmentSubmissionService assignmentSubmissionService;

    // Öğrenci ödev teslim eder
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentSubmissionResponse submitAssignment(
            @Valid @RequestBody AssignmentSubmissionCreateRequest request) {

        return assignmentSubmissionService.submitAssignment(request);
    }

    // ID ile teslim getir
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AssignmentSubmissionResponse getSubmissionById(
            @PathVariable Long id) {

        return assignmentSubmissionService.getSubmissionById(id);
    }

    // Bütün teslimleri getir
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentSubmissionResponse> getAllSubmissions() {

        return assignmentSubmissionService.getAllSubmissions();
    }

    // Öğrencinin teslimlerini getir
    @GetMapping("/student/{studentId}")
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentSubmissionResponse> getSubmissionsByStudentId(
            @PathVariable Long studentId) {

        return assignmentSubmissionService.getSubmissionsByStudentId(studentId);
    }

    // Ödeve ait teslimleri getir
    @GetMapping("/assignment/{assignmentId}")
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentSubmissionResponse> getSubmissionsByAssignmentId(
            @PathVariable Long assignmentId) {

        return assignmentSubmissionService.getSubmissionsByAssignmentId(assignmentId);
    }

    // Öğrenci teslimini günceller
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AssignmentSubmissionResponse updateSubmission(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentSubmissionUpdateRequest request) {

        return assignmentSubmissionService.updateSubmission(id, request);
    }

    // Öğretmen ödevi değerlendirir
    @PatchMapping("/{id}/review")
    @ResponseStatus(HttpStatus.OK)
    public AssignmentSubmissionResponse reviewSubmission(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentSubmissionReviewRequest request) {

        return assignmentSubmissionService.reviewSubmission(id, request);
    }

    // Teslimi sil
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubmission(@PathVariable Long id) {

        assignmentSubmissionService.deleteSubmission(id);
    }
}
