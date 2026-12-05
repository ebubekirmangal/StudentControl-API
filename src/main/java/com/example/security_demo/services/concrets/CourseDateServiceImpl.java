package com.example.security_demo.services.concrets;

import com.example.security_demo.entities.Course;
import com.example.security_demo.repositories.CourseDateRepository;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.services.abstracts.CourseDateService;
import com.example.security_demo.services.dtos.requests.course_date.CourseDateCreateRequest;
import com.example.security_demo.services.dtos.requests.course_date.CourseDateUpdateRequest;
import com.example.security_demo.services.dtos.response.course_date.CourseDateResponse;
import com.example.security_demo.services.mappers.CourseDateMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseDateServiceImpl implements CourseDateService {

    private final CourseDateRepository courseDateRepository;
    private final CourseRepository courseRepository;
    private final CourseDateMapper courseDateMapper;


    @Override
    public CourseDateResponse createCourseDate(CourseDateCreateRequest request) {
        return null;
    }

    @Override
    public CourseDateResponse getCourseDateById(Long id) {
        return null;
    }

    @Override
    public List<CourseDateResponse> getAllCourseDates() {
        return List.of();
    }

    @Override
    public List<CourseDateResponse> getCourseDatesByCourseId(Long courseId) {
        return List.of();
    }

    @Override
    public CourseDateResponse updateCourseDate(Long id, CourseDateUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteCourseDate(Long id) {

    }
}
