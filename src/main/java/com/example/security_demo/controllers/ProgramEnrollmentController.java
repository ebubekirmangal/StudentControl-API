package com.example.security_demo.controllers;

import com.example.security_demo.services.abstracts.ProgramEnrollmentService;
import com.example.security_demo.services.dtos.requests.program_enrollment.CreateProgramEnrollmentRequest;
import com.example.security_demo.services.dtos.response.program_enrollment.ProgramEnrollmentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/program-enrollments")
@RequiredArgsConstructor
public class ProgramEnrollmentController {

    private final ProgramEnrollmentService programEnrollmentService;

    // Programa öğrenci kaydı oluşturma
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProgramEnrollmentResponse createProgramEnrollment(
            @Valid @RequestBody CreateProgramEnrollmentRequest request) {

        return programEnrollmentService.createProgramEnrollment(request);
    }

    // ID ile program kaydını getir
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public ProgramEnrollmentResponse getProgramEnrollmentById(
            @PathVariable Long id) {

        return programEnrollmentService.getProgramEnrollmentById(id);
    }

    // Bütün program kayıtlarını getir
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public List<ProgramEnrollmentResponse> getAllProgramEnrollments() {

        return programEnrollmentService.getAllProgramEnrollments();
    }

    // Program kaydını askıya al
    @PatchMapping("/{id}/suspend")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void suspendProgramEnrollment(@PathVariable Long id) {

        programEnrollmentService.suspendProgramEnrollment(id);
    }

    // Program kaydını iptal et
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelProgramEnrollment(@PathVariable Long id) {

        programEnrollmentService.cancelProgramEnrollment(id);
    }

    // Program kaydını tamamla
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeProgramEnrollment(@PathVariable Long id) {

        programEnrollmentService.completeProgramEnrollment(id);
    }
}
