package com.example.security_demo.repositories;

import com.example.security_demo.entities.CourseResource;
import com.example.security_demo.entities.enums.CourseResourceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseResourceRepository extends JpaRepository<CourseResource, Long> {

    List<CourseResource> findAllByCourse_Id(Long courseId);

    List<CourseResource> findAllByCourse_IdAndStatus(
            Long courseId,
            CourseResourceStatus status
    );

    List<CourseResource> findAllByStatus(CourseResourceStatus status);
}
