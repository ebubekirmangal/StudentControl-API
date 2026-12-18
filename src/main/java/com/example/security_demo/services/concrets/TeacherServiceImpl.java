package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.LessonSession;
import com.example.security_demo.entities.Teacher;
import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.entities.User;
import com.example.security_demo.entities.enums.LessonSessionStatus;
import com.example.security_demo.entities.enums.Role;
import com.example.security_demo.entities.enums.TeacherAssignmentStatus;
import com.example.security_demo.repositories.TeacherRepository;
import com.example.security_demo.repositories.UserRepository;
import com.example.security_demo.services.abstracts.TeacherService;
import com.example.security_demo.services.dtos.requests.teacher.TeacherCreateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherMeUpdateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherUpdateRequest;
import com.example.security_demo.services.dtos.response.teacher.TeacherResponse;
import com.example.security_demo.services.mappers.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public TeacherResponse createTeacher(TeacherCreateRequest request) {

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
        user.setRole(Role.TEACHER);
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        Teacher teacher = teacherMapper.toEntity(request);
        teacher.setUser(savedUser);

        Teacher savedTeacher = teacherRepository.save(teacher);

        return teacherMapper.toResponse(savedTeacher);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherById(Long id) {

        requireAdmin();

        Teacher teacher = findTeacherById(id);

        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherResponse> getAllTeachers() {

        requireAdmin();

        return teacherRepository.findAll()
                .stream()
                .map(teacherMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public TeacherResponse updateTeacher(Long id, TeacherUpdateRequest request) {

        requireAdmin();

        Teacher teacher = findTeacherById(id);

        teacherMapper.updateEntity(request, teacher);

        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional
    public void deactivateTeacher(Long id) {

        requireAdmin();

        Teacher teacher = findTeacherById(id);
        User user = teacher.getUser();

        if (!user.isEnabled()) {
            throw new BusinessException("Teacher is already inactive");
        }

        LocalDateTime now = LocalDateTime.now();

        user.setEnabled(false);

        for (TeacherAssignment assignment : teacher.getTeacherAssignments()) {

            if (assignment.getStatus() != TeacherAssignmentStatus.ACTIVE) {
                continue;
            }

            assignment.setStatus(TeacherAssignmentStatus.ENDED);
            assignment.setEndedAt(now);

            for (LessonSession session : assignment.getLessonSessions()) {

                if (session.getStartDateTime().isAfter(now)
                        && session.getLessonSessionStatus() == LessonSessionStatus.SCHEDULED) {

                    session.setLessonSessionStatus(LessonSessionStatus.CANCELLED);
                }
            }
        }
    }

    @Override
    @Transactional
    public void activateTeacher(Long id) {

        requireAdmin();

        Teacher teacher = findTeacherById(id);
        User user = teacher.getUser();

        if (user.isEnabled()) {
            throw new BusinessException("Teacher is already active");
        }

        user.setEnabled(true);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getMyProfile() {

        Teacher teacher = teacherRepository.findByUser_Email(getCurrentUserEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional
    public TeacherResponse updateMyProfile(TeacherMeUpdateRequest request) {

        Teacher teacher = teacherRepository.findByUser_Email(getCurrentUserEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        User user = teacher.getUser();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());

        return teacherMapper.toResponse(teacher);
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private Teacher findTeacherById(Long id) {

        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found id: " + id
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

