package com.example.security_demo.repositories;

import com.example.security_demo.entities.AssignmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentSubmissionRepository
        extends JpaRepository<AssignmentSubmission, Long> {

    List<AssignmentSubmission> findAllByEnrollment_Student_Id(Long studentId);

    List<AssignmentSubmission> findAllByAssignment_Id(Long assignmentId);

    Optional<AssignmentSubmission> findByIdAndEnrollment_Student_User_Email(
            Long id,
            String email
    );

    List<AssignmentSubmission> findAllByEnrollment_Student_User_Email(
            String email
    );
    boolean existsByEnrollment_IdAndAssignment_Id(
            Long enrollmentId,
            Long assignmentId
    );
}