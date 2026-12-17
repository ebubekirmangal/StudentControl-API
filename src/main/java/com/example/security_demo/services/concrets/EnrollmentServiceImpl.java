package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.*;
import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.entities.enums.LessonSessionStatus;
import com.example.security_demo.repositories.*;
import com.example.security_demo.services.abstracts.EnrollmentService;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentCreateRequest;
import com.example.security_demo.services.dtos.response.enrollment.EnrollmentResponse;
import com.example.security_demo.services.mappers.EnrollmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final LessonSessionRepository lessonSessionRepository;
    private final SessionEnrollmentRepository sessionEnrollmentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentMapper enrollmentMapper;


    @Override
    @Transactional
    public EnrollmentResponse enrollStudent(EnrollmentCreateRequest request) {

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (!course.isActive()) {
            throw new BusinessException("Cannot enroll in an inactive course");
        }

        if (enrollmentRepository.existsByStudent_IdAndCourse_Id(
                request.getStudentId(), request.getCourseId())) {
            throw new DuplicateResourceException("Student is already enrolled in this course");
        }

        long activeStudentCount = enrollmentRepository.countByCourse_IdAndEnrollmentStatus(
                course.getId(), EnrollmentStatus.ACTIVE
        );

        if (activeStudentCount >= course.getMaxStudents()) {
            throw new BusinessException("Course capacity is full");
        }

        Enrollment enrollment = enrollmentMapper.toEntity(request);
        enrollment.setCourse(course);
        enrollment.setStudent(student);

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        // Öğrenciyi gelecekteki ders oturumlarına otomatik ata
        if (savedEnrollment.getEnrollmentStatus() == EnrollmentStatus.ACTIVE) {

            List<LessonSession> upcomingSessions =
                    lessonSessionRepository
                            .findAllByTeacherAssignment_Course_IdAndLessonSessionStatusAndStartDateTimeAfter(
                                    course.getId(),
                                    LessonSessionStatus.SCHEDULED,
                                    LocalDateTime.now()
                            );

            List<SessionEnrollment> assignments = upcomingSessions.stream()
                    .filter(session -> !sessionEnrollmentRepository
                            .existsByLessonSession_IdAndEnrollment_Id(
                                    session.getId(),
                                    savedEnrollment.getId()
                            ))
                    .map(session -> {
                        SessionEnrollment sessionEnrollment = new SessionEnrollment();

                        sessionEnrollment.setLessonSession(session);
                        sessionEnrollment.setEnrollment(savedEnrollment);
                        sessionEnrollment.setAttendanceStatus(AttendanceStatus.ASSIGNED);

                        return sessionEnrollment;
                    })
                    .toList();

            sessionEnrollmentRepository.saveAll(assignments);
        }

        return enrollmentMapper.toResponse(savedEnrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentResponse getEnrollmentById(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Enrollment not found"));
        return enrollmentMapper.toResponse(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getAllEnrollments() {

        List<Enrollment> enrollments =enrollmentRepository.findAll();

        return enrollments.stream().map(enrollmentMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByStudentId(Long studentId) {

        List<Enrollment> enrollments = enrollmentRepository.findAllByStudent_Id(studentId);

        return enrollments.stream().map(enrollmentMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByCourseId(Long courseId) {

        List<Enrollment> enrollments = enrollmentRepository.findAllByCourse_Id(courseId);

        return enrollments.stream().map(enrollmentMapper::toResponse).toList();
    }

    private void cancelFutureSessionEnrollments(Enrollment enrollment) {

        LocalDateTime now = LocalDateTime.now();

        for (SessionEnrollment sessionEnrollment : enrollment.getSessionEnrollments()) {

            LessonSession lessonSession = sessionEnrollment.getLessonSession();

            if (lessonSession.getStartDateTime().isAfter(now)
                    && lessonSession.getLessonSessionStatus() == LessonSessionStatus.SCHEDULED
                    && sessionEnrollment.getAttendanceStatus() == AttendanceStatus.ASSIGNED) {

                sessionEnrollment.setAttendanceStatus(AttendanceStatus.CANCELLED);
            }
        }
    }

    @Override
    @Transactional
    public void suspendEnrollment(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Enrollment not found"));

        if (enrollment.getEnrollmentStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessException("Only active enrollments can be suspended");
        }

        enrollment.setEnrollmentStatus(EnrollmentStatus.SUSPENDED);

        cancelFutureSessionEnrollments(enrollment);
    }

    @Override
    @Transactional
    public void cancelEnrollment(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Enrollment not found"));

        if (enrollment.getEnrollmentStatus() != EnrollmentStatus.ACTIVE
                && enrollment.getEnrollmentStatus() != EnrollmentStatus.SUSPENDED) {
            throw new BusinessException("Enrollment cannot be cancelled");
        }

        enrollment.setEnrollmentStatus(EnrollmentStatus.CANCELLED);

        cancelFutureSessionEnrollments(enrollment);
    }

    @Override
    @Transactional
    public void completeEnrollment(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Enrollment not found"));

        if (enrollment.getEnrollmentStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessException("Only active enrollments can be completed");
        }

        enrollment.setEnrollmentStatus(EnrollmentStatus.COMPLETED);

        cancelFutureSessionEnrollments(enrollment);
    }
}
