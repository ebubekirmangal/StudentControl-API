package com.example.security_demo.repositories;

import com.example.security_demo.entities.LessonSessionStudent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonSessionStudentRepository extends JpaRepository<LessonSessionStudent,Long> {
}
