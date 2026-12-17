package com.example.security_demo.repositories;

import com.example.security_demo.entities.CourseDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseDefinitionRepository extends JpaRepository<CourseDefinition,Long> {

    boolean existsByCode(String code);
}
