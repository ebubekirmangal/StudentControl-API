package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.assignment.AssignmentCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment.AssignmentResponse;

import java.util.List;

public interface AssignmentService {

    AssignmentResponse createAssignment(AssignmentCreateRequest request);

    AssignmentResponse getAssignmentById(Long id);

    List<AssignmentResponse> getAllAssignments();

    List<AssignmentResponse> getAssignmentsByCourseId(Long courseId);

    AssignmentResponse updateAssignment(
            Long id,
            AssignmentUpdateRequest request
    );

    void deleteAssignment(Long id);
}
