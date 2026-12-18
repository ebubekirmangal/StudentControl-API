package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.AssignmentService;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment.AssignmentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    // Ödev oluştur
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse createAssignment(
            @Valid @RequestBody AssignmentCreateRequest request) {

        return assignmentService.createAssignment(request);
    }

    // ID ile ödev getir
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public AssignmentResponse getAssignmentById(
            @PathVariable Long id) {

        return assignmentService.getAssignmentById(id);
    }

    // Bütün ödevleri getir
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentResponse> getAllAssignments() {

        return assignmentService.getAllAssignments();
    }

    // Derse ait ödevleri getir
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public List<AssignmentResponse> getAssignmentsByCourseId(
            @PathVariable Long courseId) {

        return assignmentService.getAssignmentsByCourseId(courseId);
    }

    // Ödev güncelle
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.OK)
    public AssignmentResponse updateAssignment(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentUpdateRequest request) {

        return assignmentService.updateAssignment(id, request);
    }

    // Ödev iptal et
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelAssignment(@PathVariable Long id) {

        assignmentService.cancelAssignment(id);
    }
}