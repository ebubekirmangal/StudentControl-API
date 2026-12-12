package com.example.security_demo.services.dtos.response.enrollment;

import com.example.security_demo.entities.enums.EnrollmentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class EnrollmentResponse {

    private Long id;

    private Long studentId;
    private String studentName;

    private Long courseId;
    private String courseName;

    private Long courseDefinitionId;

    private Long programEnrollmentId;

    private LocalDate enrollmentDate;

    private EnrollmentStatus enrollmentStatus;
}