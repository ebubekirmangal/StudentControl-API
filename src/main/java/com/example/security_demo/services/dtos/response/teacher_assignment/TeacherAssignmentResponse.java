package com.example.security_demo.services.dtos.response.teacher_assignment;

import com.example.security_demo.entities.enums.TeacherAssignmentStatus;
import com.example.security_demo.entities.enums.TeachingBranch;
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
    private TeachingBranch teachingBranch;

    private TeacherAssignmentStatus status;

    private LocalDateTime assignedAt;
    private LocalDateTime endedAt;
}
