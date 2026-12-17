package com.example.security_demo.controllers;


import com.example.security_demo.services.abstracts.ProgramService;
import com.example.security_demo.services.dtos.requests.program.ProgramCreateRequest;
import com.example.security_demo.services.dtos.requests.program.ProgramUpdateRequest;
import com.example.security_demo.services.dtos.response.program.ProgramResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/programs")
@RequiredArgsConstructor
public class ProgramController {

    private final ProgramService programService;

    // Program oluştur
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProgramResponse createProgram(
            @Valid @RequestBody ProgramCreateRequest request) {

        return programService.createProgram(request);
    }

    // Program güncelle
    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public ProgramResponse updateProgram(
            @PathVariable Long id,
            @Valid @RequestBody ProgramUpdateRequest request) {

        return programService.updateProgram(id, request);
    }

    // ID ile program getir
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public ProgramResponse getProgramById(@PathVariable Long id) {

        return programService.getProgramById(id);
    }

    // Bütün programları getir
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'TEACHER', 'STUDENT')")
    @ResponseStatus(HttpStatus.OK)
    public List<ProgramResponse> getAllPrograms() {

        return programService.getAllPrograms();
    }

    // Programı pasifleştir
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateProgram(@PathVariable Long id) {

        programService.deactivateProgram(id);
    }

    // Programı aktifleştir
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activateProgram(@PathVariable Long id) {

        programService.activateProgram(id);
    }
}
