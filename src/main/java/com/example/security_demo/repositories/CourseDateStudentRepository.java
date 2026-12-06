package com.example.security_demo.repositories;

import com.example.security_demo.entities.CourseDateStudent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseDateStudentRepository extends JpaRepository<CourseDateStudent,Long> {
}
