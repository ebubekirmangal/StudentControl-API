package com.example.security_demo.repositories;

import com.example.security_demo.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student,Long> {

    Optional<Student> findByUser_Id(Long userId);

    Optional<Student> findById(Long id);

    Optional<Student> findByUser_Email(String email);

    Optional<Student> findByStudentNumber(String studentNumber);

    boolean existsByStudentNumber(String studentNumber);
}
