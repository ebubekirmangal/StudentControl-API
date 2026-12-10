package com.example.security_demo.repositories;

import com.example.security_demo.entities.LessonSessionStudent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LessonSessionStudentRepository extends JpaRepository<LessonSessionStudent,Long> {

    List<LessonSessionStudent> findAllByLessonSession_Id(Long lessonSessionId);

    List<LessonSessionStudent> findAllByEnrollment_Id(Long enrollmentId);

    Optional<LessonSessionStudent> findByLessonSession_IdAndEnrollment_Id(
            Long lessonSessionId,
            Long enrollmentId
    );

    boolean existsByLessonSession_IdAndEnrollment_Id(
            Long lessonSessionId,
            Long enrollmentId
    );
}
