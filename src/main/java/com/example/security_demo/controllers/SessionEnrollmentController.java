package com.example.security_demo.controllers;

import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.services.abstracts.SessionEnrollmentService;
import com.example.security_demo.services.dtos.response.lesson_session_student.SessionEnrollmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/session-enrollments")
@RequiredArgsConstructor
public class SessionEnrollmentController {

    private final SessionEnrollmentService sessionEnrollmentService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionEnrollmentResponse create(
            @RequestParam Long lessonSessionId,
            @RequestParam Long enrollmentId
    ) {
        return sessionEnrollmentService.create(lessonSessionId, enrollmentId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    public SessionEnrollmentResponse getById(@PathVariable Long id) {
        return sessionEnrollmentService.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<SessionEnrollmentResponse> getAll() {
        return sessionEnrollmentService.getAll();
    }

    @GetMapping("/lesson-session/{lessonSessionId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    public List<SessionEnrollmentResponse> getByLessonSessionId(
            @PathVariable Long lessonSessionId
    ) {
        return sessionEnrollmentService.getByLessonSessionId(lessonSessionId);
    }

    @GetMapping("/enrollment/{enrollmentId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    public List<SessionEnrollmentResponse> getByEnrollmentId(
            @PathVariable Long enrollmentId
    ) {
        return sessionEnrollmentService.getByEnrollmentId(enrollmentId);
    }

    @PatchMapping("/{id}/attendance")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    public SessionEnrollmentResponse updateAttendance(
            @PathVariable Long id,
            @RequestParam AttendanceStatus attendanceStatus
    ) {
        return sessionEnrollmentService.updateAttendance(id, attendanceStatus);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelAssignment(@PathVariable Long id) {
        sessionEnrollmentService.cancelAssignment(id);
    }
}

