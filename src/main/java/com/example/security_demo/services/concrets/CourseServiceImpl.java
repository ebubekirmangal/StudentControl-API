package com.example.security_demo.services.concrets;

import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.services.abstracts.CourseService;
import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.mappers.CourseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;


    @Override
    public CourseResponse createCourse(CourseCreateRequest request) {
        return null;
    }

    @Override
    public CourseResponse getCourseById(Long id) {
        return null;
    }

    @Override
    public List<CourseResponse> getAllCourses() {
        return List.of();
    }

    @Override
    public CourseResponse updateCourse(Long id, CourseUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteCourse(Long id) {

    }
}
