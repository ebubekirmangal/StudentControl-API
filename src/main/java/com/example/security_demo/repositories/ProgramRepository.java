package com.example.security_demo.repositories;

import com.example.security_demo.entities.Program;
import com.example.security_demo.entities.enums.EducationTrack;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgramRepository extends JpaRepository<Program,Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Program> findAllByActiveTrue();

    List<Program> findAllByEducationTrack(EducationTrack educationTrack);
}
