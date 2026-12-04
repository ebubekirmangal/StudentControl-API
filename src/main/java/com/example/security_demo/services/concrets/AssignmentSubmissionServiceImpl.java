package com.example.security_demo.services.concrets;

import com.example.security_demo.repositories.AssignmentSubmissionRepository;
import com.example.security_demo.services.abstracts.AssignmentSubmissionService;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionResponse;
import com.example.security_demo.services.mappers.AssignmentSubmissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentSubmissionServiceImpl implements AssignmentSubmissionService {

    private final AssignmentSubmissionRepository assSRepository;
    private final AssignmentSubmissionMapper assSMapper;


    @Override
    public AssignmentSubmissionResponse submitAssignment(AssignmentSubmissionCreateRequest request) {
        return null;
    }

    @Override
    public AssignmentSubmissionResponse getSubmissionById(Long id) {
        return null;
    }

    @Override
    public List<AssignmentSubmissionResponse> getAllSubmissions() {
        return List.of();
    }

    @Override
    public List<AssignmentSubmissionResponse> getSubmissionsByStudentId(Long studentId) {
        return List.of();
    }

    @Override
    public List<AssignmentSubmissionResponse> getSubmissionsByAssignmentId(Long assignmentId) {
        return List.of();
    }

    @Override
    public AssignmentSubmissionResponse updateSubmission(Long id, AssignmentSubmissionUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteSubmission(Long id) {

    }
}
