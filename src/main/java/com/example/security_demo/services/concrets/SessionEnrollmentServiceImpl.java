package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.LessonSession;
import com.example.security_demo.entities.SessionEnrollment;
import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.entities.enums.LessonSessionStatus;
import com.example.security_demo.entities.enums.TeacherAssignmentStatus;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.repositories.LessonSessionRepository;
import com.example.security_demo.repositories.SessionEnrollmentRepository;
import com.example.security_demo.repositories.TeacherAssignmentRepository;
import com.example.security_demo.services.abstracts.SessionEnrollmentService;
import com.example.security_demo.services.dtos.response.lesson_session_student.SessionEnrollmentResponse;
import com.example.security_demo.services.mappers.SessionEnrollmentMapper;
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
public class SessionEnrollmentServiceImpl implements SessionEnrollmentService {

    private final SessionEnrollmentRepository sessionEnrollmentRepository;
    private final LessonSessionRepository lessonSessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final TeacherAssignmentRepository teacherAssignmentRepository;
    private final SessionEnrollmentMapper sessionEnrollmentMapper;

    @Override
    @Transactional
    public SessionEnrollmentResponse create(Long lessonSessionId, Long enrollmentId) {

        LessonSession lessonSession = lessonSessionRepository.findById(lessonSessionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson session not found id: " + lessonSessionId
                ));

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Enrollment not found id: " + enrollmentId
                ));

        // ADMIN veya oturumun öğretmeni işlem yapabilir.
        validateTeacherSessionAccess(lessonSession);

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException("Only scheduled lessons accept students");
        }

        if (!lessonSession.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Students cannot be assigned after the lesson starts");
        }

        if (enrollment.getEnrollmentStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessException("Enrollment is not active");
        }

        Long lessonCourseId = lessonSession.getTeacherAssignment().getCourse().getId();
        Long enrollmentCourseId = enrollment.getCourse().getId();

        if (!lessonCourseId.equals(enrollmentCourseId)) {
            throw new BusinessException("Student does not belong to this course");
        }

        if (sessionEnrollmentRepository.existsByLessonSession_IdAndEnrollment_Id(
                lessonSessionId, enrollmentId)) {
            throw new DuplicateResourceException(
                    "Student is already assigned to this lesson session"
            );
        }

        SessionEnrollment sessionEnrollment = new SessionEnrollment();
        sessionEnrollment.setLessonSession(lessonSession);
        sessionEnrollment.setEnrollment(enrollment);
        sessionEnrollment.setAttendanceStatus(AttendanceStatus.ASSIGNED);

        SessionEnrollment saved = sessionEnrollmentRepository.save(sessionEnrollment);

        return sessionEnrollmentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionEnrollmentResponse getById(Long id) {

        SessionEnrollment sessionEnrollment = findSessionEnrollmentById(id);

        validateSessionEnrollmentReadAccess(sessionEnrollment);

        return sessionEnrollmentMapper.toResponse(sessionEnrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionEnrollmentResponse> getAll() {

        requireAdmin();

        return sessionEnrollmentMapper.toResponseList(
                sessionEnrollmentRepository.findAll()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionEnrollmentResponse> getByLessonSessionId(Long lessonSessionId) {

        LessonSession lessonSession = lessonSessionRepository.findById(lessonSessionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson session not found id: " + lessonSessionId
                ));

        validateCourseAccess(
                lessonSession.getTeacherAssignment().getCourse().getId()
        );

        return sessionEnrollmentMapper.toResponseList(
                sessionEnrollmentRepository.findAllByLessonSession_Id(lessonSessionId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionEnrollmentResponse> getByEnrollmentId(Long enrollmentId) {

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Enrollment not found id: " + enrollmentId
                ));

        validateEnrollmentReadAccess(enrollment);

        return sessionEnrollmentMapper.toResponseList(
                sessionEnrollmentRepository.findAllByEnrollment_Id(enrollmentId)
        );
    }

    @Override
    @Transactional
    public SessionEnrollmentResponse updateAttendance(
            Long id,
            AttendanceStatus attendanceStatus
    ) {

        SessionEnrollment sessionEnrollment = findSessionEnrollmentById(id);

        validateTeacherSessionAccess(sessionEnrollment.getLessonSession());

        LessonSession lessonSession = sessionEnrollment.getLessonSession();

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException(
                    "Attendance can only be updated for scheduled lessons"
            );
        }

        if (sessionEnrollment.getAttendanceStatus() == AttendanceStatus.CANCELLED) {
            throw new BusinessException("Cancelled assignment cannot be marked");
        }

        if (attendanceStatus == null
                || attendanceStatus == AttendanceStatus.ASSIGNED
                || attendanceStatus == AttendanceStatus.CANCELLED) {
            throw new BusinessException("Invalid attendance status");
        }

        sessionEnrollment.setAttendanceStatus(attendanceStatus);
        sessionEnrollment.setMarkedAt(LocalDateTime.now());

        return sessionEnrollmentMapper.toResponse(sessionEnrollment);
    }

    @Override
    @Transactional
    public void cancelAssignment(Long id) {

        SessionEnrollment sessionEnrollment = findSessionEnrollmentById(id);

        validateTeacherSessionAccess(sessionEnrollment.getLessonSession());

        LessonSession lessonSession = sessionEnrollment.getLessonSession();

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException("Only scheduled lessons can be modified");
        }

        if (sessionEnrollment.getAttendanceStatus() != AttendanceStatus.ASSIGNED) {
            throw new BusinessException("Only unmarked assignments can be cancelled");
        }

        sessionEnrollment.setAttendanceStatus(AttendanceStatus.CANCELLED);
    }

    // --------------------------------------------------
    // SECURITY HELPERS
    // --------------------------------------------------

    private void validateSessionEnrollmentReadAccess(SessionEnrollment sessionEnrollment) {

        if (hasAuthority("ADMIN")) {
            return;
        }

        if (hasAuthority("TEACHER")) {
            validateTeacherSessionAccess(sessionEnrollment.getLessonSession());
            return;
        }

        if (hasAuthority("STUDENT")) {
            String email = getCurrentUserEmail();

            boolean isOwner = sessionEnrollment.getEnrollment()
                    .getStudent()
                    .getUser()
                    .getEmail()
                    .equals(email);

            if (!isOwner) {
                throw new AccessDeniedException(
                        "You do not have access to this session enrollment"
                );
            }

            return;
        }

        throw new AccessDeniedException("You are not authorized");
    }

    private void validateEnrollmentReadAccess(Enrollment enrollment) {

        if (hasAuthority("ADMIN")) {
            return;
        }

        if (hasAuthority("STUDENT")) {
            boolean isOwner = enrollment.getStudent()
                    .getUser()
                    .getEmail()
                    .equals(getCurrentUserEmail());

            if (!isOwner) {
                throw new AccessDeniedException(
                        "You do not have access to this enrollment"
                );
            }

            return;
        }

        if (hasAuthority("TEACHER")) {
            validateTeacherCourseAccess(enrollment.getCourse().getId());
            return;
        }

        throw new AccessDeniedException("You are not authorized");
    }

    private void validateCourseAccess(Long courseId) {

        if (hasAuthority("ADMIN")) {
            return;
        }

        if (hasAuthority("TEACHER")) {
            validateTeacherCourseAccess(courseId);
            return;
        }

        if (hasAuthority("STUDENT")) {
            boolean hasEnrollment = enrollmentRepository
                    .findByStudent_User_EmailAndCourse_IdAndEnrollmentStatus(
                            getCurrentUserEmail(),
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

        throw new AccessDeniedException("You are not authorized");
    }

    private void validateTeacherCourseAccess(Long courseId) {

        boolean hasAssignment = teacherAssignmentRepository.existsByCourse_IdAndTeacher_User_EmailAndStatus(
                        courseId,
                        getCurrentUserEmail(),
                        TeacherAssignmentStatus.ACTIVE
                );

        if (!hasAssignment) {
            throw new AccessDeniedException(
                    "You are not assigned to this course"
            );
        }
    }

    private void validateTeacherSessionAccess(LessonSession lessonSession) {

        if (hasAuthority("ADMIN")) {
            return;
        }

        if (!hasAuthority("TEACHER")) {
            throw new AccessDeniedException(
                    "You are not authorized to manage this lesson session"
            );
        }

        boolean isAssignedTeacher = lessonSession.getTeacherAssignment()
                .getTeacher()
                .getUser()
                .getEmail()
                .equals(getCurrentUserEmail());

        if (!isAssignedTeacher) {
            throw new AccessDeniedException(
                    "You are not the teacher assigned to this lesson session"
            );
        }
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
                        grantedAuthority.getAuthority().equals(authority));
    }

    private String getCurrentUserEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            throw new AccessDeniedException("Authentication required");
        }

        return authentication.getName();
    }

    private SessionEnrollment findSessionEnrollmentById(Long id) {

        return sessionEnrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Session enrollment not found id: " + id
                ));
    }
}