package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionCreateRequest;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionUpdateRequest;
import com.example.security_demo.services.dtos.response.lesson_session.LessonSessionResponse;

import java.util.List;

public interface LessonSessionService {

    LessonSessionResponse createCourseDate(LessonSessionCreateRequest request);

    LessonSessionResponse getCourseDateById(Long id);

    List<LessonSessionResponse> getAllCourseDates();

    List<LessonSessionResponse> getCourseDatesByCourseId(Long courseId);

    LessonSessionResponse updateCourseDate(
            Long id,
            LessonSessionUpdateRequest request
    );

    void deleteCourseDate(Long id);
}
