package com.example.security_demo.repositories;

import com.example.security_demo.entities.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findAllByCourse_Id(Long courseId);

    List<Assignment> findAllByLessonSession_Id(Long lessonSessionId);

    List<Assignment> findAllByCourse_IdOrderByDeadlineAsc(Long courseId);
}
