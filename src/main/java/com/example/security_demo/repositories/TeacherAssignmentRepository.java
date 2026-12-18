package com.example.security_demo.repositories;

import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.entities.enums.TeacherAssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherAssignmentRepository extends JpaRepository<TeacherAssignment,Long> {

    boolean existsByCourse_IdAndStatus(
            Long courseId, TeacherAssignmentStatus status);

    boolean existsByCourse_IdAndTeacher_User_EmailAndStatus(
            Long courseId,
            String email,
            TeacherAssignmentStatus status
    );


    Optional<TeacherAssignment> findByCourse_IdAndTeacher_IdAndStatus(
            Long courseId,
            Long teacherId,
            TeacherAssignmentStatus status);

    List<TeacherAssignment> findAllByCourse_IdAndStatus(
            Long courseId, TeacherAssignmentStatus status);

    List<TeacherAssignment> findAllByTeacher_IdAndStatus(
            Long teacherId, TeacherAssignmentStatus status);

    List<TeacherAssignment> findAllByTeacher_User_EmailAndStatus(
            String email,
            TeacherAssignmentStatus status
    );
}
