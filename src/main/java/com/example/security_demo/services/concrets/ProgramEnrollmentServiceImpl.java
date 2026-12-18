package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.Program;
import com.example.security_demo.entities.ProgramEnrollment;
import com.example.security_demo.entities.Student;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.entities.enums.ProgramEnrollmentStatus;
import com.example.security_demo.repositories.ProgramEnrollmentRepository;
import com.example.security_demo.repositories.ProgramRepository;
import com.example.security_demo.repositories.StudentRepository;
import com.example.security_demo.services.abstracts.EnrollmentService;
import com.example.security_demo.services.abstracts.ProgramEnrollmentService;
import com.example.security_demo.services.dtos.requests.program_enrollment.CreateProgramEnrollmentRequest;
import com.example.security_demo.services.dtos.response.program_enrollment.ProgramEnrollmentResponse;
import com.example.security_demo.services.mappers.ProgramEnrollmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ProgramEnrollmentServiceImpl implements ProgramEnrollmentService {

    private final ProgramEnrollmentRepository programEnrollmentRepository;
    private final StudentRepository studentRepository;
    private final ProgramRepository programRepository;
    private final EnrollmentService enrollmentService;
    private final ProgramEnrollmentMapper programEnrollmentMapper;

    @Override
    @Transactional
    public ProgramEnrollmentResponse createProgramEnrollment(
            CreateProgramEnrollmentRequest request) {

        requireAdmin();

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        Program program = programRepository.findById(request.getProgramId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Program not found"));

        if (!student.getUser().isEnabled()) {
            throw new BusinessException("Cannot enroll an inactive student");
        }

        if (!program.isActive()) {
            throw new BusinessException("Cannot enroll in an inactive program");
        }

        if (programEnrollmentRepository
                .existsByStudent_IdAndProgram_IdAndStatus(
                        student.getId(),
                        program.getId(),
                        ProgramEnrollmentStatus.ACTIVE)) {

            throw new DuplicateResourceException(
                    "Student already has an active enrollment in this program");
        }

        ProgramEnrollment programEnrollment = new ProgramEnrollment();
        programEnrollment.setStudent(student);
        programEnrollment.setProgram(program);
        programEnrollment.setStatus(ProgramEnrollmentStatus.ACTIVE);

        ProgramEnrollment saved =
                programEnrollmentRepository.save(programEnrollment);

        return programEnrollmentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProgramEnrollmentResponse getProgramEnrollmentById(Long id) {

        requireAdmin();

        ProgramEnrollment programEnrollment =
                findProgramEnrollmentById(id);

        return programEnrollmentMapper.toResponse(programEnrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramEnrollmentResponse> getAllProgramEnrollments() {

        requireAdmin();

        return programEnrollmentRepository.findAll()
                .stream()
                .map(programEnrollmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void suspendProgramEnrollment(Long id) {

        requireAdmin();

        ProgramEnrollment programEnrollment =
                findProgramEnrollmentById(id);

        if (programEnrollment.getStatus()
                != ProgramEnrollmentStatus.ACTIVE) {

            throw new BusinessException(
                    "Only active program enrollments can be suspended");
        }

        for (Enrollment enrollment : programEnrollment.getEnrollments()) {

            if (enrollment.getEnrollmentStatus() == EnrollmentStatus.ACTIVE) {
                enrollmentService.suspendEnrollment(enrollment.getId());
            }
        }

        programEnrollment.setStatus(ProgramEnrollmentStatus.SUSPENDED);
    }

    @Override
    @Transactional
    public void cancelProgramEnrollment(Long id) {

        requireAdmin();

        ProgramEnrollment programEnrollment =
                findProgramEnrollmentById(id);

        if (programEnrollment.getStatus() != ProgramEnrollmentStatus.ACTIVE
                && programEnrollment.getStatus()
                != ProgramEnrollmentStatus.SUSPENDED) {

            throw new BusinessException(
                    "Only active or suspended program enrollments can be cancelled");
        }

        for (Enrollment enrollment : programEnrollment.getEnrollments()) {

            if (enrollment.getEnrollmentStatus() == EnrollmentStatus.ACTIVE
                    || enrollment.getEnrollmentStatus()
                    == EnrollmentStatus.SUSPENDED) {

                enrollmentService.cancelEnrollment(enrollment.getId());
            }
        }

        programEnrollment.setStatus(ProgramEnrollmentStatus.CANCELLED);
        programEnrollment.setEndedAt(LocalDateTime.now());
    }

    @Override
    @Transactional
    public void completeProgramEnrollment(Long id) {

        requireAdmin();

        ProgramEnrollment programEnrollment =
                findProgramEnrollmentById(id);

        if (programEnrollment.getStatus()
                != ProgramEnrollmentStatus.ACTIVE) {

            throw new BusinessException(
                    "Only active program enrollments can be completed");
        }

        if (programEnrollment.getEnrollments().isEmpty()) {
            throw new BusinessException(
                    "Program enrollment has no course enrollments");
        }

        boolean allCompleted = programEnrollment.getEnrollments()
                .stream()
                .allMatch(enrollment ->
                        enrollment.getEnrollmentStatus()
                                == EnrollmentStatus.COMPLETED);

        if (!allCompleted) {
            throw new BusinessException(
                    "All course enrollments must be completed first");
        }

        programEnrollment.setStatus(ProgramEnrollmentStatus.COMPLETED);
        programEnrollment.setEndedAt(LocalDateTime.now());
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
                    "You are not authorized to perform this operation");
        }
    }

    private ProgramEnrollment findProgramEnrollmentById(Long id) {

        return programEnrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Program enrollment not found"));
    }
}
