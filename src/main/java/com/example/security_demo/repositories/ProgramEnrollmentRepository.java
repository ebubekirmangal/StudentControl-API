package com.example.security_demo.repositories;

import com.example.security_demo.entities.ProgramEnrollment;
import com.example.security_demo.entities.enums.ProgramEnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgramEnrollmentRepository extends JpaRepository<ProgramEnrollment,Long> {

    boolean existsByStudent_IdAndProgram_IdAndStatus(
            Long studentId,
            Long programId,
            ProgramEnrollmentStatus status
    );

    List<ProgramEnrollment> findAllByStudent_Id(Long studentId);

    List<ProgramEnrollment> findAllByProgram_Id(Long programId);
}
