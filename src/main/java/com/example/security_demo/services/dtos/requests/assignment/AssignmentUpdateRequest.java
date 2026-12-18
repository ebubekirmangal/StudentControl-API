package com.example.security_demo.services.dtos.requests.assignment;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssignmentUpdateRequest {

    @Size(max = 150)
    private String title;

    @Size(max = 2000)
    private String description;

    @Future
    private LocalDateTime deadline;

    @Positive
    private Integer maxScore;

    @Size(max = 2048)
    private String fileUrl;
}
