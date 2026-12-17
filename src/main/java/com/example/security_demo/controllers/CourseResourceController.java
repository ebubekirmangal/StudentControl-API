package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.CourseResourceService;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceCreateRequest;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceUpdateRequest;
import com.example.security_demo.services.dtos.response.course_resource.CourseResourceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course-resources")
@RequiredArgsConstructor
public class CourseResourceController {

    private final CourseResourceService courseResourceService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResourceResponse createResource(
            @Valid @RequestBody CourseResourceCreateRequest request) {

        return courseResourceService.createResource(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public CourseResourceResponse getResourceById(@PathVariable Long id) {

        return courseResourceService.getResourceById(id);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public List<CourseResourceResponse> getAllResources() {

        return courseResourceService.getAllResources();
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public List<CourseResourceResponse> getResourcesByCourseId(
            @PathVariable Long courseId) {

        return courseResourceService.getResourcesByCourseId(courseId);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public CourseResourceResponse updateResource(
            @PathVariable Long id,
            @Valid @RequestBody CourseResourceUpdateRequest request) {

        return courseResourceService.updateResource(id, request);
    }

    @PatchMapping("/{id}/delete")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteResource(@PathVariable Long id) {

        courseResourceService.deleteResource(id);
    }
}