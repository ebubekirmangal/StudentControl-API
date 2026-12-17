package com.example.security_demo.services.dtos.requests.program_enrollment;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProgramEnrollmentRequest {

    @NotNull
    private Long studentId;

    @NotNull
    private Long programId;
}
