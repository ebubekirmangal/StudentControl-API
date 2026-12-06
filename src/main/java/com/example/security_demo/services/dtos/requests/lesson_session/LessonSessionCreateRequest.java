package com.example.security_demo.services.dtos.requests.lesson_session;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LessonSessionCreateRequest {

    @NotNull
    private Long courseId;

    @NotNull
    private Long teacherId;

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private LocalDateTime startDateTime;

    @NotNull
    private LocalDateTime endDateTime;

    private String meetingLink;

}
