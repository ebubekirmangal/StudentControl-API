package com.example.security_demo.services.concrets;

import com.example.security_demo.repositories.AssignmentRepository;
import com.example.security_demo.services.abstracts.AssignmentService;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment.AssignmentResponse;
import com.example.security_demo.services.mappers.AssignmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentMapper assignmentMapper;


    @Override
    public AssignmentResponse createAssignment(AssignmentCreateRequest request) {
        return null;
    }

    @Override
    public AssignmentResponse getAssignmentById(Long id) {
        return null;
    }

    @Override
    public List<AssignmentResponse> getAllAssignments() {
        return List.of();
    }

    @Override
    public List<AssignmentResponse> getAssignmentsByCourseId(Long courseId) {
        return List.of();
    }

    @Override
    public AssignmentResponse updateAssignment(Long id, AssignmentUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteAssignment(Long id) {

    }
}
