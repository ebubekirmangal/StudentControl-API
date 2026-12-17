package com.example.security_demo.services.abstracts;

import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.services.dtos.response.lesson_session_student.SessionEnrollmentResponse;

import java.util.List;

public interface SessionEnrollmentService {

    SessionEnrollmentResponse create(
            Long lessonSessionId,
            Long enrollmentId
    );

    SessionEnrollmentResponse getById(Long id);

    List<SessionEnrollmentResponse> getAll();

    List<SessionEnrollmentResponse> getByLessonSessionId(Long lessonSessionId);

    List<SessionEnrollmentResponse> getByEnrollmentId(Long enrollmentId);

    SessionEnrollmentResponse updateAttendance(
            Long id,
            AttendanceStatus attendanceStatus
    );

    void cancelAssignment(Long id);
}

