package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Program;
import com.example.security_demo.repositories.ProgramRepository;
import com.example.security_demo.services.abstracts.ProgramService;
import com.example.security_demo.services.dtos.requests.program.ProgramCreateRequest;
import com.example.security_demo.services.dtos.requests.program.ProgramUpdateRequest;
import com.example.security_demo.services.dtos.response.program.ProgramResponse;
import com.example.security_demo.services.mappers.ProgramMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
public class ProgramServiceImpl implements ProgramService {

    private final ProgramRepository programRepository;
    private final ProgramMapper programMapper;

    @Override
    @Transactional
    public ProgramResponse createProgram(ProgramCreateRequest request) {

        requireAdmin();

        if (programRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(
                    "Program name already exists"
            );
        }

        Program program = programMapper.toEntity(request);

        Program savedProgram = programRepository.save(program);

        return programMapper.toResponse(savedProgram);
    }

    @Override
    @Transactional
    public ProgramResponse updateProgram(
            Long id,
            ProgramUpdateRequest request) {

        requireAdmin();

        Program program = findProgramById(id);

        if (programRepository.existsByNameIgnoreCaseAndIdNot(
                request.getName(), id)) {

            throw new DuplicateResourceException(
                    "Program name already exists"
            );
        }

        programMapper.updateProgram(request, program);

        return programMapper.toResponse(program);
    }

    @Override
    @Transactional(readOnly = true)
    public ProgramResponse getProgramById(Long id) {

        return programMapper.toResponse(findProgramById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramResponse> getAllPrograms() {

        return programRepository.findAll()
                .stream()
                .map(programMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deactivateProgram(Long id) {

        requireAdmin();

        Program program = findProgramById(id);

        if (!program.isActive()) {
            throw new BusinessException(
                    "Program is already inactive"
            );
        }

        program.setActive(false);
    }

    @Override
    @Transactional
    public void activateProgram(Long id) {

        requireAdmin();

        Program program = findProgramById(id);

        if (program.isActive()) {
            throw new BusinessException(
                    "Program is already active"
            );
        }

        program.setActive(true);
    }

    private void requireAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException(
                    "You are not authorized to perform this operation"
            );
        }
    }

    private Program findProgramById(Long id) {

        return programRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Program not found"
                        ));
    }
}

