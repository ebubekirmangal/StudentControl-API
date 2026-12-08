package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.TeacherService;
import com.example.security_demo.services.dtos.requests.student.StudentCreateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentUpdateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherCreateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherUpdateRequest;
import com.example.security_demo.services.dtos.response.student.StudentResponse;
import com.example.security_demo.services.dtos.response.teacher.TeacherResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public TeacherResponse createTeacher(@RequestBody @Valid TeacherCreateRequest request){
        return teacherService.createTeacher(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TeacherResponse getTeacherById(@PathVariable Long id){
        return teacherService.getTeacherById(id);
    }

    @GetMapping("/all-teachers")
    @ResponseStatus(HttpStatus.OK)
    public List<TeacherResponse> getAllTeachers() {
        return teacherService.getAllTeachers();
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TeacherResponse updateTeacher(@PathVariable Long id, @RequestBody @Valid TeacherUpdateRequest request) {
        return teacherService.updateTeacher(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
    }
}
