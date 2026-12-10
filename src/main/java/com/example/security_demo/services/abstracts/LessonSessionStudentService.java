package com.example.security_demo.services.abstracts;

import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.services.dtos.response.lesson_session_student.LessonSessionStudentResponse;

import java.util.List;

public interface LessonSessionStudentService{

    LessonSessionStudentResponse create(
            Long lessonSessionId,
            Long enrollmentId
    );

    LessonSessionStudentResponse getById(Long id);

    List<LessonSessionStudentResponse> getAll();

    List<LessonSessionStudentResponse> getByLessonSessionId(Long lessonSessionId);

    List<LessonSessionStudentResponse> getByEnrollmentId(Long enrollmentId);

    LessonSessionStudentResponse updateAttendance(
            Long id,
            AttendanceStatus attendanceStatus
    );

    void delete(Long id);
}

