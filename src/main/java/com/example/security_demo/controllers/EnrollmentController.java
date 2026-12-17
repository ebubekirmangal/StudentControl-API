package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.EnrollmentService;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentCreateRequest;
import com.example.security_demo.services.dtos.response.enrollment.EnrollmentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enrollStudent(@RequestBody @Valid EnrollmentCreateRequest request){
        return enrollmentService.enrollStudent(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EnrollmentResponse getEnrollmentById(@PathVariable Long id){
        return enrollmentService.getEnrollmentById(id);
    }
    @GetMapping("/student/{studentId}")
    @ResponseStatus(HttpStatus.OK)
    public List<EnrollmentResponse> getEnrollmentsByStudentId(@PathVariable Long studentId){
        return enrollmentService.getEnrollmentsByStudentId(studentId);
    }
    @GetMapping("/course/{courseId}")
    @ResponseStatus(HttpStatus.OK)
    public List<EnrollmentResponse> getEnrollmentsByCourseId(@PathVariable Long courseId){
        return enrollmentService.getEnrollmentsByCourseId(courseId);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<EnrollmentResponse> getAllEnrollments() {
        return enrollmentService.getAllEnrollments();
    }

    @PatchMapping("/{id}/suspend")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void suspendEnrollment(@PathVariable Long id) {
        enrollmentService.suspendEnrollment(id);
    }

    @PatchMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelEnrollment(@PathVariable Long id) {
        enrollmentService.cancelEnrollment(id);
    }

    @PatchMapping("/{id}/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeEnrollment(@PathVariable Long id) {
        enrollmentService.completeEnrollment(id);
    }
}
