package com.example.security_demo.services.dtos.response.program_enrollment;

import com.example.security_demo.entities.enums.ProgramEnrollmentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ProgramEnrollmentResponse {

    private Long id;
    private Long studentId;
    private Long programId;
    private ProgramEnrollmentStatus status;
    private LocalDateTime enrolledAt;
    private LocalDateTime endedAt;
}
