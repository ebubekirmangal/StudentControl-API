package com.example.security_demo.repositories;

import com.example.security_demo.entities.LessonSession;
import com.example.security_demo.entities.enums.LessonSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LessonSessionRepository extends JpaRepository<LessonSession, Long> {

    boolean existsByTeacherAssignment_Teacher_IdAndLessonSessionStatusAndStartDateTimeLessThanAndEndDateTimeGreaterThan(
            Long teacherId,
            LessonSessionStatus status,
            LocalDateTime newEndDateTime,
            LocalDateTime newStartDateTime
    );

    boolean existsByTeacherAssignment_Teacher_IdAndIdNotAndLessonSessionStatusAndStartDateTimeLessThanAndEndDateTimeGreaterThan(
            Long teacherId,
            Long lessonSessionId,
            LessonSessionStatus status,
            LocalDateTime newEndDateTime,
            LocalDateTime newStartDateTime
    );

    List<LessonSession> findAllByTeacherAssignment_Course_Id(Long courseId);

    List<LessonSession> findAllByTeacherAssignment_Teacher_IdAndStartDateTimeLessThanAndEndDateTimeGreaterThan(
            Long teacherId,
            LocalDateTime newEndDateTime,
            LocalDateTime newStartDateTime
    );
    List<LessonSession> findAllByTeacherAssignment_Course_IdAndLessonSessionStatusAndStartDateTimeAfter(
            Long courseId,
            LessonSessionStatus status,
            LocalDateTime dateTime
    );
}
