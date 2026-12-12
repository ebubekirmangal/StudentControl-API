package com.example.security_demo.controllers;

import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.services.abstracts.SessionEnrollmentService;
import com.example.security_demo.services.dtos.response.lesson_session_student.SessionEnrollmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/session-enrollments")
@RequiredArgsConstructor
public class SessionEnrollmentController {

    private final SessionEnrollmentService sessionEnrollmentService;

    // Manuel öğrenci atama
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionEnrollmentResponse create(
            @RequestParam Long lessonSessionId,
            @RequestParam Long enrollmentId
    ) {
        return sessionEnrollmentService.create(lessonSessionId, enrollmentId);
    }

    // ID ile kayıt getir
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public SessionEnrollmentResponse getById(@PathVariable Long id) {
        return sessionEnrollmentService.getById(id);
    }

    // Tüm kayıtları getir
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<SessionEnrollmentResponse> getAll() {
        return sessionEnrollmentService.getAll();
    }

    // Ders oturumundaki öğrencileri getir
    @GetMapping("/lesson-session/{lessonSessionId}")
    @ResponseStatus(HttpStatus.OK)
    public List<SessionEnrollmentResponse> getByLessonSessionId(
            @PathVariable Long lessonSessionId
    ) {
        return sessionEnrollmentService.getByLessonSessionId(lessonSessionId);
    }

    // Öğrencinin ders oturumlarını getir
    @GetMapping("/enrollment/{enrollmentId}")
    @ResponseStatus(HttpStatus.OK)
    public List<SessionEnrollmentResponse> getByEnrollmentId(
            @PathVariable Long enrollmentId
    ) {
        return sessionEnrollmentService.getByEnrollmentId(enrollmentId);
    }

    // Yoklama durumunu güncelle
    @PatchMapping("/{id}/attendance")
    @ResponseStatus(HttpStatus.OK)
    public SessionEnrollmentResponse updateAttendance(
            @PathVariable Long id,
            @RequestParam AttendanceStatus attendanceStatus
    ) {
        return sessionEnrollmentService.updateAttendance(id, attendanceStatus);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sessionEnrollmentService.delete(id);
    }
}

