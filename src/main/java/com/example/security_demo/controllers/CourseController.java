package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.CourseService;
import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse createCourse(@RequestBody @Valid CourseCreateRequest request){
        return courseService.createCourse(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CourseResponse getCourseById(@PathVariable Long id){
        return courseService.getCourseById(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<CourseResponse> getAllCourses() {
        return courseService.getAllCourses();
    }
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CourseResponse updateCourse(@PathVariable Long id, @RequestBody @Valid CourseUpdateRequest request) {
        return courseService.updateCourse(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateCourse(@PathVariable Long id) {

        courseService.deactivateCourse(id);
    }

    @PatchMapping("/{id}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activateCourse(@PathVariable Long id) {

        courseService.activateCourse(id);
    }
}
