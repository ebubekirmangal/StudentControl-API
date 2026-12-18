package com.example.security_demo.repositories;

import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findAllByStudent_Id(Long studentId);

    List<Enrollment> findAllByCourse_Id(Long courseId);

    List<Enrollment> findAllByCourse_IdAndEnrollmentStatus(
            Long courseId,
            EnrollmentStatus enrollmentStatus
    );

    List<Enrollment> findAllByStudent_User_EmailAndEnrollmentStatus(
            String email,
            EnrollmentStatus enrollmentStatus
    );

    Optional<Enrollment> findByStudent_User_EmailAndCourse_IdAndEnrollmentStatus(
            String email,
            Long courseId,
            EnrollmentStatus enrollmentStatus
    );
    boolean existsByStudent_IdAndCourse_Id(Long studentId, Long courseId);

    long countByCourse_IdAndEnrollmentStatus(Long courseId, EnrollmentStatus enrollmentStatus);
}
