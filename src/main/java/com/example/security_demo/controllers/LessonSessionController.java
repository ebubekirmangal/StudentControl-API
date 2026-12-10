package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.LessonSessionService;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionCreateRequest;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionUpdateRequest;
import com.example.security_demo.services.dtos.response.lesson_session.LessonSessionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lesson-sessions")
@RequiredArgsConstructor
public class LessonSessionController {

    private final LessonSessionService lessonSessionService;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonSessionResponse createLessonSession(
            @Valid @RequestBody LessonSessionCreateRequest request) {
        return lessonSessionService.createLessonSession(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public LessonSessionResponse getLessonSessionById(
            @PathVariable Long id) {
        return lessonSessionService.getLessonSessionById(id);
    }

    @GetMapping("/all-sessions")
    @ResponseStatus(HttpStatus.OK)
    public List<LessonSessionResponse> getAllLessonSessions() {
        return lessonSessionService.getAllLessonSessions();
    }

    @GetMapping("/course/{courseId}")
    @ResponseStatus(HttpStatus.OK)
    public List<LessonSessionResponse> getLessonSessionsByCourseId(
            @PathVariable Long courseId) {
        return lessonSessionService.getLessonSessionsByCourseId(courseId);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public LessonSessionResponse updateLessonSession(
            @PathVariable Long id,
            @Valid @RequestBody LessonSessionUpdateRequest request) {
        return lessonSessionService.updateLessonSession(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLessonSession(@PathVariable Long id) {
        lessonSessionService.deleteLessonSession(id);
    }
}
