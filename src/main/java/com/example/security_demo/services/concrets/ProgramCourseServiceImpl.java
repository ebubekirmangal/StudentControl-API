package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.CourseDefinition;
import com.example.security_demo.entities.Program;
import com.example.security_demo.entities.ProgramCourse;
import com.example.security_demo.repositories.CourseDefinitionRepository;
import com.example.security_demo.repositories.ProgramCourseRepository;
import com.example.security_demo.repositories.ProgramRepository;
import com.example.security_demo.services.abstracts.ProgramCourseService;
import com.example.security_demo.services.dtos.requests.program_course.ProgramCourseCreateRequest;
import com.example.security_demo.services.dtos.requests.program_course.ProgramCourseUpdateRequest;
import com.example.security_demo.services.dtos.response.program_course.ProgramCourseResponse;
import com.example.security_demo.services.mappers.ProgramCourseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class ProgramCourseServiceImpl implements ProgramCourseService {

    private final ProgramCourseRepository programCourseRepository;
    private final ProgramRepository programRepository;
    private final CourseDefinitionRepository courseDefinitionRepository;
    private final ProgramCourseMapper programCourseMapper;

    @Override
    @Transactional
    public ProgramCourseResponse createProgramCourse(
            ProgramCourseCreateRequest request) {

        requireAdmin();

        Program program = programRepository.findById(request.getProgramId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Program not found"));

        CourseDefinition courseDefinition =
                courseDefinitionRepository.findById(request.getCourseDefinitionId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Course definition not found"));

        validateProgramAndCourseDefinition(program, courseDefinition);

        Optional<ProgramCourse> existing =
                programCourseRepository.findByProgram_IdAndCourseDefinition_Id(
                        program.getId(),
                        courseDefinition.getId()
                );

        if (existing.isPresent()) {

            ProgramCourse programCourse = existing.get();

            if (programCourse.isActive()) {
                throw new DuplicateResourceException(
                        "Course already exists in this program");
            }

            if (programCourseRepository
                    .existsByProgram_IdAndDisplayOrderAndIdNot(
                            program.getId(),
                            request.getDisplayOrder(),
                            programCourse.getId())) {

                throw new DuplicateResourceException(
                        "Display order already exists in this program");
            }

            programCourse.setMandatory(request.isMandatory());
            programCourse.setDisplayOrder(request.getDisplayOrder());
            programCourse.setActive(true);

            return programCourseMapper.toResponse(programCourse);
        }

        if (programCourseRepository.existsByProgram_IdAndDisplayOrder(
                program.getId(), request.getDisplayOrder())) {

            throw new DuplicateResourceException(
                    "Display order already exists in this program");
        }

        ProgramCourse programCourse =
                programCourseMapper.toEntity(request);

        programCourse.setProgram(program);
        programCourse.setCourseDefinition(courseDefinition);

        ProgramCourse saved = programCourseRepository.save(programCourse);

        return programCourseMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProgramCourseResponse updateProgramCourse(
            Long id,
            ProgramCourseUpdateRequest request) {

        requireAdmin();

        ProgramCourse programCourse = findProgramCourseById(id);

        if (programCourseRepository
                .existsByProgram_IdAndDisplayOrderAndIdNot(
                        programCourse.getProgram().getId(),
                        request.getDisplayOrder(),
                        id)) {

            throw new DuplicateResourceException(
                    "Display order already exists in this program");
        }

        programCourseMapper.updateProgramCourse(request, programCourse);

        return programCourseMapper.toResponse(programCourse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProgramCourseResponse getProgramCourseById(Long id) {

        return programCourseMapper.toResponse(findProgramCourseById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramCourseResponse> getAllProgramCourses() {

        requireAdmin();

        return programCourseRepository.findAll()
                .stream()
                .map(programCourseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramCourseResponse> getProgramCoursesByProgramId(
            Long programId) {

        if (!programRepository.existsById(programId)) {
            throw new ResourceNotFoundException("Program not found");
        }

        return programCourseRepository
                .findAllByProgram_IdAndActiveTrue(programId)
                .stream()
                .sorted(Comparator.comparing(ProgramCourse::getDisplayOrder))
                .map(programCourseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deactivateProgramCourse(Long id) {

        requireAdmin();

        ProgramCourse programCourse = findProgramCourseById(id);

        if (!programCourse.isActive()) {
            throw new BusinessException(
                    "Program course is already inactive");
        }

        programCourse.setActive(false);
    }

    @Override
    @Transactional
    public void activateProgramCourse(Long id) {

        requireAdmin();

        ProgramCourse programCourse = findProgramCourseById(id);

        if (programCourse.isActive()) {
            throw new BusinessException(
                    "Program course is already active");
        }

        validateProgramAndCourseDefinition(
                programCourse.getProgram(),
                programCourse.getCourseDefinition()
        );

        programCourse.setActive(true);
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

    private ProgramCourse findProgramCourseById(Long id) {

        return programCourseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Program course not found"));
    }

    private void validateProgramAndCourseDefinition(
            Program program,
            CourseDefinition courseDefinition) {

        if (!program.isActive()) {
            throw new BusinessException(
                    "Cannot add a course to an inactive program");
        }

        if (!courseDefinition.isActive()) {
            throw new BusinessException(
                    "Cannot add an inactive course definition to a program");
        }

        if (!courseDefinition.getEducationTracks()
                .contains(program.getEducationTrack())) {

            throw new BusinessException(
                    "Course definition is not compatible with program education track");
        }
    }
}
