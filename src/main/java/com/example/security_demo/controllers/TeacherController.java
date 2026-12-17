package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.TeacherService;
import com.example.security_demo.services.dtos.requests.teacher.TeacherCreateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherMeUpdateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherUpdateRequest;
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

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeacherResponse createTeacher(@RequestBody @Valid TeacherCreateRequest request){
        return teacherService.createTeacher(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TeacherResponse getTeacherById(@PathVariable Long id){
        return teacherService.getTeacherById(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<TeacherResponse> getAllTeachers() {
        return teacherService.getAllTeachers();
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TeacherResponse updateTeacher(@PathVariable Long id, @RequestBody @Valid TeacherUpdateRequest request) {
        return teacherService.updateTeacher(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateTeacher(@PathVariable Long id) {
        teacherService.deactivateTeacher(id);
    }

    @PatchMapping("/{id}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activateTeacher(@PathVariable Long id) {
        teacherService.activateTeacher(id);
    }

    @PreAuthorize("hasAuthority('TEACHER')")
    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public TeacherResponse getMyProfile() {
        return teacherService.getMyProfile();
    }

    @PreAuthorize("hasAuthority('TEACHER')")
    @PatchMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public TeacherResponse updateMyProfile(
            @Valid @RequestBody TeacherMeUpdateRequest request) {

        return teacherService.updateMyProfile(request);
    }
}
