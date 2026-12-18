package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.Teacher;
import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.entities.enums.TeacherAssignmentStatus;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.repositories.TeacherAssignmentRepository;
import com.example.security_demo.repositories.TeacherRepository;
import com.example.security_demo.services.abstracts.TeacherAssignmentService;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherAssignmentResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherInfoResponse;
import com.example.security_demo.services.mappers.CourseMapper;
import com.example.security_demo.services.mappers.TeacherAssignmentMapper;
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
public class TeacherAssignmentServiceImpl implements TeacherAssignmentService {

    private final TeacherAssignmentRepository teacherAssignmentRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherAssignmentMapper teacherAssignmentMapper;
    private final CourseMapper courseMapper;

    @Override
    @Transactional
    public TeacherAssignmentResponse assignTeacherToCourse(
            Long courseId,
            Long teacherId
    ) {

        requireAdmin();

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found id: " + courseId
                ));

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found id: " + teacherId
                ));

        if (!course.isActive()) {
            throw new BusinessException("Course is not active");
        }

        if (!teacher.getUser().isEnabled()) {
            throw new BusinessException("Teacher is not active");
        }

        if (teacher.getTeachingBranch()
                != course.getCourseDefinition().getSubjectBranch()) {

            throw new BusinessException(
                    "Teacher branch does not match course subject branch"
            );
        }

        if (teacherAssignmentRepository.existsByCourse_IdAndStatus(
                courseId,
                TeacherAssignmentStatus.ACTIVE
        )) {
            throw new DuplicateResourceException(
                    "Course already has an active teacher"
            );
        }

        TeacherAssignment teacherAssignment = new TeacherAssignment();

        teacherAssignment.setCourse(course);
        teacherAssignment.setTeacher(teacher);
        teacherAssignment.setStatus(TeacherAssignmentStatus.ACTIVE);

        TeacherAssignment savedTeacherAssignment =
                teacherAssignmentRepository.save(teacherAssignment);

        return teacherAssignmentMapper.toResponse(savedTeacherAssignment);
    }

    @Override
    @Transactional
    public void removeTeacherFromCourse(Long courseId, Long teacherId) {

        requireAdmin();

        TeacherAssignment teacherAssignment =
                teacherAssignmentRepository
                        .findByCourse_IdAndTeacher_IdAndStatus(
                                courseId,
                                teacherId,
                                TeacherAssignmentStatus.ACTIVE
                        )
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Active teacher assignment not found"
                        ));

        teacherAssignment.setStatus(TeacherAssignmentStatus.ENDED);
        teacherAssignment.setEndedAt(LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherInfoResponse> getTeachersByCourse(Long courseId) {

        requireAdmin();

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException(
                    "Course not found id: " + courseId
            );
        }

        List<TeacherAssignment> teacherAssignments =
                teacherAssignmentRepository.findAllByCourse_IdAndStatus(
                        courseId,
                        TeacherAssignmentStatus.ACTIVE
                );

        return teacherAssignments.stream()
                .map(courseMapper::toTeacherInfo)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByTeacher(Long teacherId) {

        requireAdmin();

        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException(
                    "Teacher not found id: " + teacherId
            );
        }

        List<TeacherAssignment> assignments =
                teacherAssignmentRepository.findAllByTeacher_IdAndStatus(
                        teacherId,
                        TeacherAssignmentStatus.ACTIVE
                );

        return assignments.stream()
                .map(assignment -> courseMapper.toResponse(
                        assignment.getCourse()
                ))
                .toList();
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

