package com.example.security_demo.controllers;

import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.services.abstracts.LessonSessionStudentService;
import com.example.security_demo.services.dtos.response.lesson_session_student.LessonSessionStudentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lesson-session-students")
@RequiredArgsConstructor
public class LessonSessionStudentController {

    private final LessonSessionStudentService lessonSessionStudentService;

    // Manuel öğrenci atama
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LessonSessionStudentResponse create(
            @RequestParam Long lessonSessionId,
            @RequestParam Long enrollmentId
    ) {
        return lessonSessionStudentService.create(lessonSessionId, enrollmentId);
    }

    // ID ile kayıt getir
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public LessonSessionStudentResponse getById(@PathVariable Long id) {
        return lessonSessionStudentService.getById(id);
    }

    // Tüm kayıtları getir
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<LessonSessionStudentResponse> getAll() {
        return lessonSessionStudentService.getAll();
    }

    // Ders oturumundaki öğrencileri getir
    @GetMapping("/lesson-session/{lessonSessionId}")
    @ResponseStatus(HttpStatus.OK)
    public List<LessonSessionStudentResponse> getByLessonSessionId(
            @PathVariable Long lessonSessionId
    ) {
        return lessonSessionStudentService.getByLessonSessionId(lessonSessionId);
    }

    // Öğrencinin ders oturumlarını getir
    @GetMapping("/enrollment/{enrollmentId}")
    @ResponseStatus(HttpStatus.OK)
    public List<LessonSessionStudentResponse> getByEnrollmentId(
            @PathVariable Long enrollmentId
    ) {
        return lessonSessionStudentService.getByEnrollmentId(enrollmentId);
    }

    // Yoklama durumunu güncelle
    @PatchMapping("/{id}/attendance")
    @ResponseStatus(HttpStatus.OK)
    public LessonSessionStudentResponse updateAttendance(
            @PathVariable Long id,
            @RequestParam AttendanceStatus attendanceStatus
    ) {
        return lessonSessionStudentService.updateAttendance(id, attendanceStatus);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        lessonSessionStudentService.delete(id);
    }
}

