package com.example.security_demo.services.dtos.requests.assignment_submission;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignmentSubmissionCreateRequest {

    @NotNull
    private Long enrollmentId;

    @NotNull
    private Long assignmentId;

    @Size(max = 2048)
    private String submissionUrl;
}
