package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.CourseDefinitionService;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionCreateRequest;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionUpdateRequest;
import com.example.security_demo.services.dtos.response.course_definition.CourseDefinitionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courseDefinitions")
@RequiredArgsConstructor
public class CourseDefinitionController {

    private final CourseDefinitionService courseDefinitionService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseDefinitionResponse createCourseDefinition(
            @RequestBody @Valid CourseDefinitionCreateRequest request) {
        return courseDefinitionService.createCourseDefinition(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    public CourseDefinitionResponse getCourseDefinitionById(@PathVariable Long id) {
        return courseDefinitionService.getCourseDefinitionById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    public List<CourseDefinitionResponse> getAllCourseDefinitions() {
        return courseDefinitionService.getAllCourseDefinitions();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public CourseDefinitionResponse updateCourseDefinition(
            @PathVariable Long id,
            @RequestBody @Valid CourseDefinitionUpdateRequest request) {
        return courseDefinitionService.updateCourseDefinition(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateCourseDefinition(@PathVariable Long id) {
        courseDefinitionService.deactivateCourseDefinition(id);
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activateCourseDefinition(@PathVariable Long id) {
        courseDefinitionService.activateCourseDefinition(id);
    }
}
