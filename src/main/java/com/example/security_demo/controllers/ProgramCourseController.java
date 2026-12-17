package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.ProgramCourseService;
import com.example.security_demo.services.dtos.requests.program_course.ProgramCourseCreateRequest;
import com.example.security_demo.services.dtos.requests.program_course.ProgramCourseUpdateRequest;
import com.example.security_demo.services.dtos.response.program_course.ProgramCourseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/program-courses")
@RequiredArgsConstructor
public class ProgramCourseController {

    private final ProgramCourseService programCourseService;

    // Programa ders ekle
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProgramCourseResponse createProgramCourse(
            @Valid @RequestBody ProgramCourseCreateRequest request) {

        return programCourseService.createProgramCourse(request);
    }

    // Program dersini güncelle
    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public ProgramCourseResponse updateProgramCourse(
            @PathVariable Long id,
            @Valid @RequestBody ProgramCourseUpdateRequest request) {

        return programCourseService.updateProgramCourse(id, request);
    }

    // ID ile program dersini getir
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public ProgramCourseResponse getProgramCourseById(
            @PathVariable Long id) {

        return programCourseService.getProgramCourseById(id);
    }

    // Bütün program derslerini getir
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public List<ProgramCourseResponse> getAllProgramCourses() {

        return programCourseService.getAllProgramCourses();
    }

    // Programa ait dersleri getir
    @GetMapping("/program/{programId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public List<ProgramCourseResponse> getProgramCoursesByProgramId(
            @PathVariable Long programId) {

        return programCourseService.getProgramCoursesByProgramId(programId);
    }

    // Program dersini pasifleştir
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateProgramCourse(@PathVariable Long id) {

        programCourseService.deactivateProgramCourse(id);
    }

    // Program dersini aktifleştir
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activateProgramCourse(@PathVariable Long id) {

        programCourseService.activateProgramCourse(id);
    }
}
