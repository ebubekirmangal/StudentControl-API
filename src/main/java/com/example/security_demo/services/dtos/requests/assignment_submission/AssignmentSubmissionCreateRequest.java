package com.example.security_demo.services.dtos.requests.assignment_submission;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignmentSubmissionCreateRequest {

    @Size(max = 2048)
    private String submissionUrl;
}
