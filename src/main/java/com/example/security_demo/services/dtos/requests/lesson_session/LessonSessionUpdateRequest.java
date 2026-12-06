package com.example.security_demo.services.dtos.requests.lesson_session;

import com.example.security_demo.entities.enums.CourseDateStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LessonSessionUpdateRequest {

    private Long teacherId;

    private String title;

    private String description;

    private LocalDateTime startDateTime;

    private LocalDateTime endDateTime;

    private String meetingLink;

    private CourseDateStatus courseDateStatus;
}
