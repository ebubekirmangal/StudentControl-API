package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.LessonSessionService;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionCreateRequest;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionUpdateRequest;
import com.example.security_demo.services.dtos.response.lesson_session.LessonSessionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lesson-sessions")
@RequiredArgsConstructor
public class LessonSessionController {

    private final LessonSessionService lessonSessionService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonSessionResponse createLessonSession(
            @Valid @RequestBody LessonSessionCreateRequest request) {
        return lessonSessionService.createLessonSession(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    public LessonSessionResponse getLessonSessionById(@PathVariable Long id) {
        return lessonSessionService.getLessonSessionById(id);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<LessonSessionResponse> getAllLessonSessions() {
        return lessonSessionService.getAllLessonSessions();
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    public List<LessonSessionResponse> getLessonSessionsByCourseId(
            @PathVariable Long courseId) {
        return lessonSessionService.getLessonSessionsByCourseId(courseId);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public LessonSessionResponse updateLessonSession(
            @PathVariable Long id,
            @Valid @RequestBody LessonSessionUpdateRequest request) {
        return lessonSessionService.updateLessonSession(id, request);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelLessonSession(@PathVariable Long id) {
        lessonSessionService.cancelLessonSession(id);
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeLessonSession(@PathVariable Long id) {
        lessonSessionService.completeLessonSession(id);
    }
}