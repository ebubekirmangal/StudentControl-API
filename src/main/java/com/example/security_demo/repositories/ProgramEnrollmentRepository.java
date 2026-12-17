package com.example.security_demo.repositories;

import com.example.security_demo.entities.ProgramEnrollment;
import com.example.security_demo.entities.enums.ProgramEnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgramEnrollmentRepository extends JpaRepository<ProgramEnrollment,Long> {

    boolean existsByStudent_IdAndProgram_IdAndStatus(
            Long studentId,
            Long programId,
            ProgramEnrollmentStatus status
    );
}
