package com.example.security_demo.repositories;

import com.example.security_demo.entities.CourseTeacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseTeacherRepository extends JpaRepository<CourseTeacher,Long> {

    boolean existsByCourse_IdAndTeacher_Id(Long courseId, Long teacherId);

    Optional<CourseTeacher> findByCourse_IdAndTeacher_Id(Long courseId, Long teacherId);

    List<CourseTeacher> findAllByCourse_Id(Long courseId);

    List<CourseTeacher> findAllByTeacher_Id(Long teacherId);
}
