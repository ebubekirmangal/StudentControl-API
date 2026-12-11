package com.example.security_demo.services.dtos.requests.assignment;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssignmentUpdateRequest {

    private String title;

    private String description;

    private LocalDateTime deadline;

    private Integer maxScore;

    private String fileUrl;

    private Long lessonSessionId;
}
