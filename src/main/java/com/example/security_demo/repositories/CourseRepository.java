package com.example.security_demo.repositories;

import com.example.security_demo.entities.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByActiveTrue();

}
