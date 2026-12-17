package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Assignment;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.LessonSession;
import com.example.security_demo.entities.enums.AssignmentStatus;
import com.example.security_demo.entities.enums.LessonSessionStatus;
import com.example.security_demo.repositories.AssignmentRepository;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.repositories.LessonSessionRepository;
import com.example.security_demo.services.abstracts.AssignmentService;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment.AssignmentResponse;
import com.example.security_demo.services.mappers.AssignmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentMapper assignmentMapper;
    private final CourseRepository courseRepository;
    private final LessonSessionRepository lessonSessionRepository;

    @Override
    @Transactional
    public AssignmentResponse createAssignment(AssignmentCreateRequest request) {

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found id: " + request.getCourseId()
                ));

        if (!course.isActive()) {
            throw new BusinessException("Course is not active");
        }

        Assignment assignment = assignmentMapper.toEntity(request);
        assignment.setCourse(course);

        if (request.getLessonSessionId() != null) {

            LessonSession lessonSession = lessonSessionRepository
                    .findById(request.getLessonSessionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Lesson session not found id: " + request.getLessonSessionId()
                    ));

            validateLessonSessionCourse(lessonSession, course);
            validateLessonSessionStatus(lessonSession);

            assignment.setLessonSession(lessonSession);
        }

        Assignment savedAssignment = assignmentRepository.save(assignment);

        return assignmentMapper.toResponse(savedAssignment);
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentResponse getAssignmentById(Long id) {

        Assignment assignment = findAssignmentById(id);

        return assignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAllAssignments() {

        return assignmentMapper.toResponseList(
                assignmentRepository.findAll()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAssignmentsByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException(
                    "Course not found id: " + courseId
            );
        }

        return assignmentMapper.toResponseList(
                assignmentRepository.findAllByCourse_IdOrderByDeadlineAsc(courseId)
        );
    }

    @Override
    @Transactional
    public AssignmentResponse updateAssignment(
            Long id,
            AssignmentUpdateRequest request
    ) {

        Assignment assignment = findAssignmentById(id);

        if (assignment.getAssignmentStatus() != AssignmentStatus.ACTIVE) {
            throw new BusinessException("Only active assignments can be updated");
        }

        if (request.getTitle() != null && request.getTitle().isBlank()) {
            throw new BusinessException("Assignment title cannot be blank");
        }

        assignmentMapper.updateEntity(request, assignment);

        return assignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional
    public void cancelAssignment(Long id) {

        Assignment assignment = findAssignmentById(id);

        if (assignment.getAssignmentStatus() != AssignmentStatus.ACTIVE) {
            throw new BusinessException("Only active assignments can be cancelled");
        }

        assignment.setAssignmentStatus(AssignmentStatus.CANCELLED);
    }

    private Assignment findAssignmentById(Long id) {

        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Assignment not found id: " + id
                ));
    }

    private void validateLessonSessionCourse(
            LessonSession lessonSession,
            Course course
    ) {

        Long sessionCourseId = lessonSession.getTeacherAssignment()
                .getCourse()
                .getId();

        if (!sessionCourseId.equals(course.getId())) {
            throw new BusinessException(
                    "Lesson session does not belong to the selected course"
            );
        }
    }

    private void validateLessonSessionStatus(LessonSession lessonSession) {

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException(
                    "Assignment can only be linked to scheduled lessons"
            );
        }
    }
}
