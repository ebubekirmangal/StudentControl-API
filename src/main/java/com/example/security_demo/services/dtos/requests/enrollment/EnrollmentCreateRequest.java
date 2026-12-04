package com.example.security_demo.services.dtos.requests.enrollment;

import com.example.security_demo.entities.enums.EnrollmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnrollmentCreateRequest {

    @NotNull
    private Long studentId;

    @NotNull
    private Long courseId;
}
