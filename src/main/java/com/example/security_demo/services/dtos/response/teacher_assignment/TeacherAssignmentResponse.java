package com.example.security_demo.services.dtos.response.teacher_assignment;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TeacherAssignmentResponse {

    private Long id;

    private Long courseId;
    private String courseName;

    private Long teacherId;
    private String teacherName;

    private LocalDateTime assignedAt;
}
