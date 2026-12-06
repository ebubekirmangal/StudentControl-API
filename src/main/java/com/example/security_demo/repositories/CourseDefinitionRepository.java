package com.example.security_demo.repositories;

import com.example.security_demo.entities.CourseDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CourseDefinitionRepository extends JpaRepository<CourseDefinition,Long> {

    Optional<CourseDefinition> findByCode(String code);

    boolean existsByCode(String code);
}
