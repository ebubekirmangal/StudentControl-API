package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.program_enrollment.CreateProgramEnrollmentRequest;
import com.example.security_demo.services.dtos.response.program_enrollment.ProgramEnrollmentResponse;

import java.util.List;

public interface ProgramEnrollmentService {

    ProgramEnrollmentResponse createProgramEnrollment(
            CreateProgramEnrollmentRequest request
    );

    ProgramEnrollmentResponse getProgramEnrollmentById(Long id);

    List<ProgramEnrollmentResponse> getAllProgramEnrollments();

    void suspendProgramEnrollment(Long id);

    void cancelProgramEnrollment(Long id);

    void completeProgramEnrollment(Long id);
}
