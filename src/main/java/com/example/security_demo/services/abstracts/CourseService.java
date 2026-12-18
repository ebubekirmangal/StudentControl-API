package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;

import java.util.List;

public interface CourseService {

    CourseResponse createCourse(CourseCreateRequest request);

    CourseResponse getCourseById(Long id);

    List<CourseResponse> getAllCourses();

    List<CourseResponse> getMyCourses();

    CourseResponse updateCourse(Long id, CourseUpdateRequest request);

    void deactivateCourse(Long id);

    void activateCourse(Long id);
}
