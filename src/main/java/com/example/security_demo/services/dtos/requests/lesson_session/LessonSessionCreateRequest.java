package com.example.security_demo.services.dtos.requests.lesson_session;

import com.example.security_demo.entities.enums.LessonDuration;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LessonSessionCreateRequest {

    @NotNull
    private Long teacherAssignmentId;

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private LocalDateTime startDateTime;

    @NotNull
    private LessonDuration lessonDuration;

    private String meetingLink;

}
