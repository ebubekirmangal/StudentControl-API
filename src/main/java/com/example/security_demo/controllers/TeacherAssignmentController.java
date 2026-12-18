package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.TeacherAssignmentService;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherAssignmentResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherInfoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher-assignments")
@RequiredArgsConstructor
public class TeacherAssignmentController {

    private final TeacherAssignmentService teacherAssignmentService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public TeacherAssignmentResponse assignTeacherToCourse(
            @RequestParam Long courseId,
            @RequestParam Long teacherId
    ) {
        return teacherAssignmentService.assignTeacherToCourse(courseId, teacherId);
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<TeacherInfoResponse> getTeachersByCourse(
            @PathVariable Long courseId
    ) {
        return teacherAssignmentService.getTeachersByCourse(courseId);
    }

    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public List<CourseResponse> getCoursesByTeacher(
            @PathVariable Long teacherId
    ) {
        return teacherAssignmentService.getCoursesByTeacher(teacherId);
    }

    @PatchMapping("/end")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTeacherFromCourse(
            @RequestParam Long courseId,
            @RequestParam Long teacherId
    ) {
        teacherAssignmentService.removeTeacherFromCourse(courseId, teacherId);
    }
}
