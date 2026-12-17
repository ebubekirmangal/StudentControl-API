package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionCreateRequest;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionUpdateRequest;
import com.example.security_demo.services.dtos.response.lesson_session.LessonSessionResponse;

import java.util.List;

public interface LessonSessionService {

    LessonSessionResponse createLessonSession(LessonSessionCreateRequest request);

    LessonSessionResponse getLessonSessionById(Long id);

    List<LessonSessionResponse> getAllLessonSessions();

    List<LessonSessionResponse> getLessonSessionsByCourseId(Long courseId);

    LessonSessionResponse updateLessonSession(
            Long id,
            LessonSessionUpdateRequest request
    );

    void cancelLessonSession(Long id);

    void completeLessonSession(Long id);
}
