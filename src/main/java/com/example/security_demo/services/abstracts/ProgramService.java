package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.program.ProgramCreateRequest;
import com.example.security_demo.services.dtos.requests.program.ProgramUpdateRequest;
import com.example.security_demo.services.dtos.response.program.ProgramResponse;

import java.util.List;

public interface ProgramService {

    ProgramResponse createProgram(ProgramCreateRequest request);

    ProgramResponse updateProgram(Long id, ProgramUpdateRequest request);

    ProgramResponse getProgramById(Long id);

    List<ProgramResponse> getAllPrograms();

    void deactivateProgram(Long id);

    void activateProgram(Long id);

}
