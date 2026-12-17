package com.example.security_demo.services.dtos.requests.assignment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssignmentCreateRequest {

    @NotNull
    private Long courseId;

    private Long lessonSessionId;

    @NotBlank
    @Size(max = 150)
    private String title;

    @Size(max = 2000)
    private String description;

    private LocalDateTime deadline;

    @Positive
    private Integer maxScore;

    @Size(max = 2048)
    private String fileUrl;
}