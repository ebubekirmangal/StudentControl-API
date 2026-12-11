package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Assignment;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.LessonSession;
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
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Assignment assignment = assignmentMapper.toEntity(request);
        assignment.setCourse(course);

        if (request.getLessonSessionId() != null) {
            LessonSession lessonSession = lessonSessionRepository
                    .findById(request.getLessonSessionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lesson session not found"));

            validateLessonSessionCourse(lessonSession, course);
            assignment.setLessonSession(lessonSession);
        }

        Assignment savedAssignment = assignmentRepository.save(assignment);

        return assignmentMapper.toResponse(savedAssignment);
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentResponse getAssignmentById(Long id) {

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        return assignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAllAssignments() {

        List<Assignment> assignments = assignmentRepository.findAll();

        return assignmentMapper.toResponseList(assignments);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAssignmentsByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found");
        }

        List<Assignment> assignments =
                assignmentRepository.findAllByCourse_IdOrderByDeadlineAsc(courseId);

        return assignmentMapper.toResponseList(assignments);
    }

    @Override
    @Transactional
    public AssignmentResponse updateAssignment(Long id, AssignmentUpdateRequest request) {

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (request.getLessonSessionId() != null) {

            LessonSession lessonSession = lessonSessionRepository
                    .findById(request.getLessonSessionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lesson session not found"));

            validateLessonSessionCourse(lessonSession, assignment.getCourse());

            assignment.setLessonSession(lessonSession);

        } else {
            assignment.setLessonSession(null);
        }

        assignmentMapper.updateEntity(request, assignment);

        Assignment updatedAssignment = assignmentRepository.save(assignment);

        return assignmentMapper.toResponse(updatedAssignment);
    }

    @Override
    @Transactional
    public void deleteAssignment(Long id) {

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        assignmentRepository.delete(assignment);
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
}
