package com.example.security_demo.repositories;

import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findAllByStudent_Id(Long studentId);

    List<Enrollment> findAllByCourse_Id(Long courseId);

    List<Enrollment> findAllByCourse_IdAndEnrollmentStatus(
            Long courseId,
            EnrollmentStatus enrollmentStatus
    );

    boolean existsByStudent_IdAndCourse_Id(Long studentId, Long courseId);

    long countByCourse_IdAndEnrollmentStatus(Long courseId, EnrollmentStatus enrollmentStatus);
}
