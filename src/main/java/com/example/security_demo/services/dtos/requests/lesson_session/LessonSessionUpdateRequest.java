package com.example.security_demo.services.dtos.requests.lesson_session;

import com.example.security_demo.entities.enums.LessonSessionStatus;
import com.example.security_demo.entities.enums.LessonDuration;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LessonSessionUpdateRequest {

    private Long teacherAssignmentId;

    private String title;

    private String description;

    private LocalDateTime startDateTime;

    private String meetingLink;

    private LessonSessionStatus lessonSessionStatus;

    private LessonDuration lessonDuration;
}
