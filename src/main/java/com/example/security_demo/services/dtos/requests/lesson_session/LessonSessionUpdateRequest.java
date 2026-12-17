package com.example.security_demo.services.dtos.requests.lesson_session;

import com.example.security_demo.entities.enums.LessonDuration;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LessonSessionUpdateRequest {

    private String title;

    private String description;

    private LocalDateTime startDateTime;

    private String meetingLink;

    private LessonDuration lessonDuration;
}
