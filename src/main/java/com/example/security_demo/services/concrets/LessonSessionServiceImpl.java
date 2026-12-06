package com.example.security_demo.services.concrets;

import com.example.security_demo.repositories.LessonSessionRepository;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.services.abstracts.LessonSessionService;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionCreateRequest;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionUpdateRequest;
import com.example.security_demo.services.dtos.response.lesson_session.LessonSessionResponse;
import com.example.security_demo.services.mappers.LessonSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonSessionServiceImpl implements LessonSessionService {

    private final LessonSessionRepository lessonSessionRepository;
    private final CourseRepository courseRepository;
    private final LessonSessionMapper lessonSessionMapper;


    @Override
    public LessonSessionResponse createCourseDate(LessonSessionCreateRequest request) {
        return null;
    }

    @Override
    public LessonSessionResponse getCourseDateById(Long id) {
        return null;
    }

    @Override
    public List<LessonSessionResponse> getAllCourseDates() {
        return List.of();
    }

    @Override
    public List<LessonSessionResponse> getCourseDatesByCourseId(Long courseId) {
        return List.of();
    }

    @Override
    public LessonSessionResponse updateCourseDate(Long id, LessonSessionUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteCourseDate(Long id) {

    }
}
