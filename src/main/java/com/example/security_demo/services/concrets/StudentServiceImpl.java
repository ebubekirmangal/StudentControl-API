package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.ProgramEnrollment;
import com.example.security_demo.entities.Student;
import com.example.security_demo.entities.User;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.entities.enums.ProgramEnrollmentStatus;
import com.example.security_demo.entities.enums.Role;
import com.example.security_demo.repositories.StudentRepository;
import com.example.security_demo.repositories.UserRepository;
import com.example.security_demo.services.abstracts.StudentService;
import com.example.security_demo.services.dtos.requests.student.StudentCreateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentMeUpdateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentUpdateRequest;
import com.example.security_demo.services.dtos.response.student.StudentResponse;
import com.example.security_demo.services.mappers.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentMapper studentMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public StudentResponse createStudent(StudentCreateRequest request) {

        requireAdmin();

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        User user = new User();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        Student student = studentMapper.toEntity(request);

        student.setStudentNumber(String.valueOf(savedUser.getId()));
        student.setUser(savedUser);

        Student savedStudent = studentRepository.save(student);

        return studentMapper.toResponse(savedStudent);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {

        requireAdmin();

        Student student = findStudentById(id);

        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {

        requireAdmin();

        return studentRepository.findAll()
                .stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {

        requireAdmin();

        Student student = findStudentById(id);

        studentMapper.updateEntity(request, student);

        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    public void deactivateStudent(Long id) {

        requireAdmin();

        Student student = findStudentById(id);
        User user = student.getUser();

        if (!user.isEnabled()) {
            throw new BusinessException("Student is already inactive");
        }

        user.setEnabled(false);

        for (Enrollment enrollment : student.getEnrollments()) {

            if (enrollment.getEnrollmentStatus() == EnrollmentStatus.ACTIVE) {
                enrollment.setEnrollmentStatus(EnrollmentStatus.SUSPENDED);
            }
        }

        for (ProgramEnrollment programEnrollment : student.getProgramEnrollments()) {

            if (programEnrollment.getStatus() == ProgramEnrollmentStatus.ACTIVE) {
                programEnrollment.setStatus(ProgramEnrollmentStatus.SUSPENDED);
            }
        }
    }

    @Override
    @Transactional
    public void activateStudent(Long id) {

        requireAdmin();

        Student student = findStudentById(id);
        User user = student.getUser();

        if (user.isEnabled()) {
            throw new BusinessException("Student is already active");
        }

        user.setEnabled(true);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getMyProfile() {

        Student student = studentRepository.findByUser_Email(getCurrentUserEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse updateMyProfile(StudentMeUpdateRequest request) {

        Student student = studentRepository.findByUser_Email(getCurrentUserEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        User user = student.getUser();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());

        return studentMapper.toResponse(student);
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private Student findStudentById(Long id) {

        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found id: " + id
                ));
    }

    private String getCurrentUserEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            throw new AccessDeniedException("Authentication required");
        }

        return authentication.getName();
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
}
