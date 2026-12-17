package com.example.security_demo.repositories;

import com.example.security_demo.entities.SessionEnrollment;
import com.example.security_demo.entities.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionEnrollmentRepository extends JpaRepository<SessionEnrollment,Long> {

    List<SessionEnrollment> findAllByLessonSession_Id(Long lessonSessionId);

    List<SessionEnrollment> findAllByEnrollment_Id(Long enrollmentId);

    boolean existsByLessonSession_IdAndEnrollment_Id(
            Long lessonSessionId,
            Long enrollmentId
    );

    boolean existsByLessonSession_IdAndAttendanceStatus(
            Long lessonSessionId,
            AttendanceStatus attendanceStatus
    );
}
