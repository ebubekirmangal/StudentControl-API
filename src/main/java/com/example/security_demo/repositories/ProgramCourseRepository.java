package com.example.security_demo.repositories;

import com.example.security_demo.entities.ProgramCourse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgramCourseRepository extends JpaRepository<ProgramCourse,Long> {

    Optional<ProgramCourse> findByProgram_IdAndCourseDefinition_Id(
            Long programId,
            Long courseDefinitionId
    );

    List<ProgramCourse> findAllByProgram_Id(Long programId);

    List<ProgramCourse> findAllByProgram_IdAndActiveTrue(Long programId);

    boolean existsByProgram_IdAndDisplayOrder(
            Long programId,
            Integer displayOrder
    );

    boolean existsByProgram_IdAndDisplayOrderAndIdNot(
            Long programId,
            Integer displayOrder,
            Long id
    );
}
