package com.example.security_demo.repositories;

import com.example.security_demo.entities.AssignmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {

    List<AssignmentSubmission> findAllByStudent_Id(Long studentId);

    List<AssignmentSubmission> findAllByAssignment_Id(Long assignmentId);

    Optional<AssignmentSubmission> findByStudent_IdAndAssignment_Id(
            Long studentId, Long assignmentId);
}
