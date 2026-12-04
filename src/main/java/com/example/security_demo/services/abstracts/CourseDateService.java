package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.course_date.CourseDateCreateRequest;
import com.example.security_demo.services.dtos.requests.course_date.CourseDateUpdateRequest;
import com.example.security_demo.services.dtos.response.course_date.CourseDateResponse;

import java.util.List;

public interface CourseDateService {

    CourseDateResponse createCourseDate(CourseDateCreateRequest request);

    CourseDateResponse getCourseDateById(Long id);

    List<CourseDateResponse> getAllCourseDates();

    List<CourseDateResponse> getCourseDatesByCourseId(Long courseId);

    CourseDateResponse updateCourseDate(
            Long id,
            CourseDateUpdateRequest request
    );

    void deleteCourseDate(Long id);
}
