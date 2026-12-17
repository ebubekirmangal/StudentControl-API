package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.StudentService;
import com.example.security_demo.services.dtos.requests.student.StudentCreateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentMeUpdateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentUpdateRequest;
import com.example.security_demo.services.dtos.response.student.StudentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse createStudent(@RequestBody @Valid StudentCreateRequest request){
        return studentService.createStudent(request);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public StudentResponse getStudentById(@PathVariable Long id){
        return studentService.getStudentById(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<StudentResponse> getAllStudents() {
        return studentService.getAllStudents();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public StudentResponse updateStudent(@PathVariable Long id, @RequestBody @Valid StudentUpdateRequest request) {
        return studentService.updateStudent(id, request);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateStudent(@PathVariable Long id) {
        studentService.deactivateStudent(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activateStudent(@PathVariable Long id) {
        studentService.activateStudent(id);
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public StudentResponse getMyProfile() {
        return studentService.getMyProfile();
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @PatchMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public StudentResponse updateMyProfile(
            @Valid @RequestBody StudentMeUpdateRequest request) {

        return studentService.updateMyProfile(request);
    }
}
