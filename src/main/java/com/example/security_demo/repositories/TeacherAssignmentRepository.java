package com.example.security_demo.repositories;

import com.example.security_demo.entities.TeacherAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherAssignmentRepository extends JpaRepository<TeacherAssignment,Long> {

    boolean existsByCourse_IdAndTeacher_Id(Long courseId, Long teacherId);

    Optional<TeacherAssignment> findByCourse_IdAndTeacher_Id(Long courseId, Long teacherId);

    List<TeacherAssignment> findAllByCourse_Id(Long courseId);

    List<TeacherAssignment> findAllByTeacher_Id(Long teacherId);
}
