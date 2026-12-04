package com.example.security_demo.services.concrets;

import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.services.abstracts.EnrollmentService;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentCreateRequest;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentUpdateRequest;
import com.example.security_demo.services.dtos.response.enrollment.EnrollmentResponse;
import com.example.security_demo.services.mappers.EnrollmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentMapper enrollmentMapper;


    @Override
    public EnrollmentResponse enrollStudent(EnrollmentCreateRequest request) {
        return null;
    }

    @Override
    public EnrollmentResponse getEnrollmentById(Long id) {
        return null;
    }

    @Override
    public List<EnrollmentResponse> getAllEnrollments() {
        return List.of();
    }

    @Override
    public List<EnrollmentResponse> getEnrollmentsByStudentId(Long studentId) {
        return List.of();
    }

    @Override
    public List<EnrollmentResponse> getEnrollmentsByCourseId(Long courseId) {
        return List.of();
    }

    @Override
    public EnrollmentResponse updateEnrollmentStatus(Long id, EnrollmentUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteEnrollment(Long id) {

    }
}
