package com.example.security_demo.services.dtos.response.assignment;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssignmentResponse {

    private Long id;

    private Long courseId;

    private String courseName;

    private Long lessonSessionId;

    private String lessonSessionTitle;

    private String title;

    private String description;

    private LocalDateTime deadline;

    private Integer maxScore;

    private String fileUrl;

    private LocalDateTime createdAt;
}
