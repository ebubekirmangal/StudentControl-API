package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.CourseResource;
import com.example.security_demo.entities.enums.CourseResourceStatus;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.entities.enums.TeacherAssignmentStatus;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.repositories.CourseResourceRepository;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.repositories.TeacherAssignmentRepository;
import com.example.security_demo.services.abstracts.CourseResourceService;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceCreateRequest;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceUpdateRequest;
import com.example.security_demo.services.dtos.response.course_resource.CourseResourceResponse;
import com.example.security_demo.services.mappers.CourseResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseResourceServiceImpl implements CourseResourceService {

    private final CourseResourceRepository courseResourceRepository;
    private final CourseResourceMapper courseResourceMapper;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final TeacherAssignmentRepository teacherAssignmentRepository;

    @Override
    @Transactional
    public CourseResourceResponse createResource(CourseResourceCreateRequest request) {

        requireAdmin();

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found id: " + request.getCourseId()
                ));

        if (!course.isActive()) {
            throw new BusinessException("Cannot add resource to inactive course");
        }

        CourseResource courseResource = courseResourceMapper.toEntity(request);
        courseResource.setCourse(course);

        CourseResource savedResource = courseResourceRepository.save(courseResource);

        return courseResourceMapper.toResponse(savedResource);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResourceResponse getResourceById(Long id) {

        CourseResource courseResource = courseResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course resource not found id: " + id
                ));

        if (courseResource.getStatus() == CourseResourceStatus.DELETED) {
            throw new ResourceNotFoundException("Course resource not found id: " + id);
        }

        validateCourseAccess(courseResource.getCourse().getId());

        return courseResourceMapper.toResponse(courseResource);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResourceResponse> getAllResources() {

        requireAdmin();

        List<CourseResource> resources =
                courseResourceRepository.findAllByStatus(CourseResourceStatus.ACTIVE);

        return courseResourceMapper.toResponseList(resources);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResourceResponse> getResourcesByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found id: " + courseId);
        }

        validateCourseAccess(courseId);

        List<CourseResource> resources =
                courseResourceRepository.findAllByCourse_IdAndStatus(
                        courseId,
                        CourseResourceStatus.ACTIVE
                );

        return courseResourceMapper.toResponseList(resources);
    }

    @Override
    @Transactional
    public CourseResourceResponse updateResource(Long id, CourseResourceUpdateRequest request) {

        requireAdmin();

        CourseResource courseResource = courseResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course resource not found id: " + id
                ));

        if (courseResource.getStatus() == CourseResourceStatus.DELETED) {
            throw new BusinessException("Deleted resource cannot be updated");
        }

        courseResourceMapper.updateEntity(request, courseResource);

        return courseResourceMapper.toResponse(courseResource);
    }

    @Override
    @Transactional
    public void deleteResource(Long id) {

        requireAdmin();

        CourseResource courseResource = courseResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course resource not found id: " + id
                ));

        if (courseResource.getStatus() == CourseResourceStatus.DELETED) {
            throw new BusinessException("Resource already deleted");
        }

        courseResource.setStatus(CourseResourceStatus.DELETED);
    }

    private void validateCourseAccess(Long courseId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (hasAuthority("ADMIN")) {
            return;
        }

        if (authentication == null) {
            throw new AccessDeniedException("Authentication required");
        }

        String email = authentication.getName();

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

    private void requireAdmin() {

        if (!hasAuthority("ADMIN")) {
            throw new AccessDeniedException(
                    "You are not authorized to perform this operation"
            );
        }
    }

    private boolean hasAuthority(String authority) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority ->
                        grantedAuthority.getAuthority().equals(authority)
                );
    }
}
