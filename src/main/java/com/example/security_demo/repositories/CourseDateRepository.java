package com.example.security_demo.repositories;

import com.example.security_demo.entities.CourseDate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseDateRepository extends JpaRepository<CourseDate, Long> {

    List<CourseDate> findAllByCourse_IdOrderByStartDateTimeAsc(Long courseId);
}
