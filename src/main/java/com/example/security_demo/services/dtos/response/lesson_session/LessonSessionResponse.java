package com.example.security_demo.services.dtos.response.lesson_session;

import com.example.security_demo.entities.enums.LessonDuration;
import com.example.security_demo.entities.enums.LessonSessionStatus;
import com.example.security_demo.entities.enums.TeachingBranch;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LessonSessionResponse {

    private Long id;

    private Long courseId;
    private String courseName;

    private Long teacherId;
    private String teacherFullName;
    private TeachingBranch teacherTeachingBranch;

    private String title;

    private String description;

    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    private String meetingLink;

    private LocalDateTime createdAt;

    private LessonSessionStatus lessonSessionStatus;
    private LessonDuration lessonDuration;

}
