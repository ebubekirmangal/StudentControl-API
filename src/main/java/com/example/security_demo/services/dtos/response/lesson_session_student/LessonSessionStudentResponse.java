package com.example.security_demo.services.dtos.response.lesson_session_student;

import com.example.security_demo.entities.enums.AttendanceStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LessonSessionStudentResponse {

    private Long id;

    private Long lessonSessionId;

    private Long enrollmentId;

    private Long studentId;

    private String studentName;

    private String studentEmail;

    private AttendanceStatus attendanceStatus;

    private LocalDateTime assignedAt;

    private LocalDateTime markedAt;
}
