package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.CourseDefinition;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.entities.enums.TeacherAssignmentStatus;
import com.example.security_demo.repositories.CourseDefinitionRepository;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.repositories.TeacherAssignmentRepository;
import com.example.security_demo.services.abstracts.CourseService;
import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.mappers.CourseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseDefinitionRepository courseDefinitionRepository;
    private final CourseMapper courseMapper;
    private final EnrollmentRepository enrollmentRepository;
    private final TeacherAssignmentRepository teacherAssignmentRepository;

    @Override
    @Transactional
    public CourseResponse createCourse(CourseCreateRequest request) {

        requireAdmin();

        CourseDefinition definition = courseDefinitionRepository
                .findById(request.getCourseDefinitionId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course definition not found"));

        if (!definition.isActive()) {
            throw new BusinessException(
                    "Cannot create course from inactive course definition"
            );
        }

        Course newCourse = courseMapper.toEntity(request);
        newCourse.setCourseDefinition(definition);

        Course savedCourse = courseRepository.save(newCourse);

        return courseMapper.toResponse(savedCourse);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found"));

        validateCourseAccess(course.getId());

        return courseMapper.toResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {

        requireAdmin();

        return courseRepository.findAll()
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getMyCourses() {

        String email = getCurrentUserEmail();

        List<Course> courses;

        if (hasAuthority("TEACHER")) {

            courses = teacherAssignmentRepository
                    .findAllByTeacher_User_EmailAndStatus(
                            email,
                            TeacherAssignmentStatus.ACTIVE
                    )
                    .stream()
                    .map(TeacherAssignment::getCourse)
                    .filter(Course::isActive)
                    .toList();

        } else if (hasAuthority("STUDENT")) {

            courses = enrollmentRepository
                    .findAllByStudent_User_EmailAndEnrollmentStatus(
                            email,
                            EnrollmentStatus.ACTIVE
                    )
                    .stream()
                    .map(Enrollment::getCourse)
                    .filter(Course::isActive)
                    .toList();

        } else {
            throw new AccessDeniedException(
                    "You are not authorized to access this resource"
            );
        }

        return courses.stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(Long id, CourseUpdateRequest request) {

        requireAdmin();

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found"));

        if (request.getAcademicTerm() == null
                && request.getCourseType() == null
                && request.getMaxStudents() == null) {

            throw new BusinessException(
                    "At least one field must be provided"
            );
        }

        if (request.getMaxStudents() != null) {

            long activeStudentCount =
                    enrollmentRepository.countByCourse_IdAndEnrollmentStatus(
                            course.getId(),
                            EnrollmentStatus.ACTIVE
                    );

            if (request.getMaxStudents() < activeStudentCount) {
                throw new BusinessException(
                        "Maximum student capacity cannot be lower than the current active student count. " +
                                "Current active students: " + activeStudentCount
                );
            }
        }

        courseMapper.updateEntity(request, course);

        return courseMapper.toResponse(course);
    }

    @Override
    @Transactional
    public void deactivateCourse(Long id) {

        requireAdmin();

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found"));

        if (!course.isActive()) {
            throw new BusinessException("Course is already inactive");
        }

        course.setActive(false);
    }

    @Override
    @Transactional
    public void activateCourse(Long id) {

        requireAdmin();

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found"));

        if (course.isActive()) {
            throw new BusinessException("Course is already active");
        }

        if (!course.getCourseDefinition().isActive()) {
            throw new BusinessException(
                    "Cannot activate course because its course definition is inactive"
            );
        }

        course.setActive(true);
    }

    // ADMIN kontrolü
    private void requireAdmin() {

        if (!hasAuthority("ADMIN")) {
            throw new AccessDeniedException(
                    "You are not authorized to perform this operation"
            );
        }
    }

    // Course erişim kontrolü
    private void validateCourseAccess(Long courseId) {

        if (hasAuthority("ADMIN")) {
            return;
        }

        String email = getCurrentUserEmail();

        if (hasAuthority("TEACHER")) {

            boolean hasAssignment =
                    teacherAssignmentRepository
                            .existsByCourse_IdAndTeacher_User_EmailAndStatus(
                                    courseId,
                                    email,
                                    TeacherAssignmentStatus.ACTIVE
                            );

            if (!hasAssignment) {
                throw new AccessDeniedException(
                        "You do not have access to this course"
                );
            }

            return;
        }

        if (hasAuthority("STUDENT")) {

            boolean hasEnrollment =
                    enrollmentRepository
                            .findByStudent_User_EmailAndCourse_IdAndEnrollmentStatus(
                                    email,
                                    courseId,
                                    EnrollmentStatus.ACTIVE
                            )
                            .isPresent();

            if (!hasEnrollment) {
                throw new AccessDeniedException(
                        "You do not have access to this course"
                );
            }

            return;
        }

        throw new AccessDeniedException(
                "You are not authorized to access this course"
        );
    }

    private String getCurrentUserEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication.getName();
    }

    private boolean hasAuthority(String authority) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority ->
                        grantedAuthority.getAuthority().equals(authority));
    }
}