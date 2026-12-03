package com.example.security_demo.repositories;

import com.example.security_demo.entities.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findAllByStudent_Id(Long studentId);

    List<Enrollment> findAllByCourse_Id(Long courseId);

    boolean existsByStudent_IdAndCourse_Id(Long studentId, Long courseId);
}
