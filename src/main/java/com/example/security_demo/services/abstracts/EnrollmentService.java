package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentCreateRequest;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentUpdateRequest;
import com.example.security_demo.services.dtos.response.enrollment.EnrollmentResponse;

import java.util.List;

public interface EnrollmentService {

    EnrollmentResponse enrollStudent(EnrollmentCreateRequest request);

    EnrollmentResponse getEnrollmentById(Long id);

    List<EnrollmentResponse> getAllEnrollments();

    List<EnrollmentResponse> getEnrollmentsByStudentId(Long studentId);

    List<EnrollmentResponse> getEnrollmentsByCourseId(Long courseId);

    EnrollmentResponse updateEnrollmentStatus(
            Long id,
            EnrollmentUpdateRequest request
    );

    void deleteEnrollment(Long id);
}
