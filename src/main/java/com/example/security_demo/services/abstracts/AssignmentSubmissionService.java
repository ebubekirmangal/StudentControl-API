package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionResponse;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionReviewRequest;

import java.util.List;


public interface AssignmentSubmissionService {

    AssignmentSubmissionResponse submitAssignment(
            AssignmentSubmissionCreateRequest request
    );

    AssignmentSubmissionResponse getSubmissionById(Long id);

    List<AssignmentSubmissionResponse> getAllSubmissions();

    List<AssignmentSubmissionResponse> getSubmissionsByStudentId(Long studentId);

    List<AssignmentSubmissionResponse> getSubmissionsByAssignmentId(Long assignmentId);

    AssignmentSubmissionResponse updateSubmission(
            Long id,
            AssignmentSubmissionUpdateRequest request
    );

    AssignmentSubmissionResponse reviewSubmission(
            Long id,
            AssignmentSubmissionReviewRequest request
    );

    void deleteSubmission(Long id);
}
