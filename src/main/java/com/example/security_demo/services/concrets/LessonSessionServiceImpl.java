package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.LessonSession;
import com.example.security_demo.entities.SessionEnrollment;
import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.entities.enums.*;
import com.example.security_demo.repositories.*;
import com.example.security_demo.services.abstracts.LessonSessionService;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionCreateRequest;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionUpdateRequest;
import com.example.security_demo.services.dtos.response.lesson_session.LessonSessionResponse;
import com.example.security_demo.services.mappers.LessonSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonSessionServiceImpl implements LessonSessionService {

    private final LessonSessionRepository lessonSessionRepository;
    private final SessionEnrollmentRepository sessionEnrollmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final TeacherAssignmentRepository teacherAssignmentRepository;
    private final LessonSessionMapper lessonSessionMapper;

    @Override
    @Transactional
    public LessonSessionResponse createLessonSession(LessonSessionCreateRequest request) {

        TeacherAssignment teacherAssignment = teacherAssignmentRepository.findById(
                request.getTeacherAssignmentId()
        ).orElseThrow(() -> new ResourceNotFoundException(
                "Teacher assignment not found id: " + request.getTeacherAssignmentId()
        ));

        validateActiveTeacherAssignment(teacherAssignment);

        if (!request.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Lesson must start in the future");
        }

        LocalDateTime endDateTime = request.getStartDateTime()
                .plusMinutes(request.getLessonDuration().getMinutes());

        validateTeacherSchedule(
                teacherAssignment.getTeacher().getId(),
                endDateTime,
                request.getStartDateTime(),
                null
        );

        LessonSession lessonSession = lessonSessionMapper.toEntity(request);
        lessonSession.setTeacherAssignment(teacherAssignment);
        lessonSession.setEndDateTime(endDateTime);

        LessonSession savedLessonSession = lessonSessionRepository.save(lessonSession);

        Long courseId = teacherAssignment.getCourse().getId();

        List<Enrollment> activeEnrollments =
                enrollmentRepository.findAllByCourse_IdAndEnrollmentStatus(
                        courseId,
                        EnrollmentStatus.ACTIVE
                );

        List<SessionEnrollment> sessionEnrollments = activeEnrollments.stream()
                .map(enrollment -> {
                    SessionEnrollment sessionEnrollment = new SessionEnrollment();

                    sessionEnrollment.setLessonSession(savedLessonSession);
                    sessionEnrollment.setEnrollment(enrollment);
                    sessionEnrollment.setAttendanceStatus(AttendanceStatus.ASSIGNED);

                    return sessionEnrollment;
                })
                .toList();

        sessionEnrollmentRepository.saveAll(sessionEnrollments);

        return lessonSessionMapper.toResponse(savedLessonSession);
    }

    @Override
    @Transactional(readOnly = true)
    public LessonSessionResponse getLessonSessionById(Long id) {

        LessonSession lessonSession = findLessonSessionById(id);

        return lessonSessionMapper.toResponse(lessonSession);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonSessionResponse> getAllLessonSessions() {

        return lessonSessionRepository.findAll()
                .stream()
                .map(lessonSessionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonSessionResponse> getLessonSessionsByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found id: " + courseId);
        }

        return lessonSessionRepository.findAllByTeacherAssignment_Course_Id(courseId)
                .stream()
                .map(lessonSessionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public LessonSessionResponse updateLessonSession(
            Long id,
            LessonSessionUpdateRequest request) {

        LessonSession lessonSession = findLessonSessionById(id);

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException(
                    "Only scheduled lessons can be updated"
            );
        }

        validateActiveTeacherAssignment(lessonSession.getTeacherAssignment());

        LocalDateTime newStartDateTime =
                request.getStartDateTime() != null
                        ? request.getStartDateTime()
                        : lessonSession.getStartDateTime();

        LessonDuration newDuration =
                request.getLessonDuration() != null
                        ? request.getLessonDuration()
                        : lessonSession.getLessonDuration();

        if (!newStartDateTime.isAfter(LocalDateTime.now())) {
            throw new BusinessException("Lesson must start in the future");
        }

        LocalDateTime newEndDateTime = newStartDateTime
                .plusMinutes(newDuration.getMinutes());

        validateTeacherSchedule(
                lessonSession.getTeacherAssignment().getTeacher().getId(),
                newEndDateTime,
                newStartDateTime,
                id
        );

        lessonSessionMapper.updateEntity(request, lessonSession);

        lessonSession.setStartDateTime(newStartDateTime);
        lessonSession.setLessonDuration(newDuration);
        lessonSession.setEndDateTime(newEndDateTime);

        return lessonSessionMapper.toResponse(lessonSession);
    }

    @Override
    @Transactional
    public void cancelLessonSession(Long id) {

        LessonSession lessonSession = findLessonSessionById(id);

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException(
                    "Only scheduled lessons can be cancelled"
            );
        }

        lessonSession.setLessonSessionStatus(LessonSessionStatus.CANCELLED);

        // Öğrencilerin henüz gerçekleşmemiş oturum atamalarını iptal et.
        List<SessionEnrollment> sessionEnrollments =
                sessionEnrollmentRepository.findAllByLessonSession_Id(id);

        sessionEnrollments.stream()
                .filter(sessionEnrollment ->
                        sessionEnrollment.getAttendanceStatus() == AttendanceStatus.ASSIGNED)
                .forEach(sessionEnrollment ->
                        sessionEnrollment.setAttendanceStatus(AttendanceStatus.CANCELLED));
    }

    @Override
    @Transactional
    public void completeLessonSession(Long id) {

        LessonSession lessonSession = findLessonSessionById(id);

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException(
                    "Only scheduled lessons can be completed"
            );
        }

        if (lessonSession.getEndDateTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException(
                    "Lesson cannot be completed before its end time"
            );
        }

        if (sessionEnrollmentRepository.existsByLessonSession_IdAndAttendanceStatus(
                id, AttendanceStatus.ASSIGNED)) {

            throw new BusinessException(
                    "All student attendance records must be marked before completing the lesson"
            );
        }

        lessonSession.setLessonSessionStatus(LessonSessionStatus.COMPLETED);
    }

    private void validateActiveTeacherAssignment(TeacherAssignment teacherAssignment) {

        if (teacherAssignment.getStatus() != TeacherAssignmentStatus.ACTIVE) {
            throw new BusinessException("Teacher assignment is not active");
        }

        if (!teacherAssignment.getTeacher().getUser().isEnabled()) {
            throw new BusinessException("Teacher is not active");
        }

        if (!teacherAssignment.getCourse().isActive()) {
            throw new BusinessException("Course is not active");
        }
    }

    private void validateTeacherSchedule(
            Long teacherId,
            LocalDateTime newEndDateTime,
            LocalDateTime newStartDateTime,
            Long excludedLessonSessionId) {

        boolean hasOverlap;

        if (excludedLessonSessionId == null) {

            hasOverlap = lessonSessionRepository
                    .existsByTeacherAssignment_Teacher_IdAndLessonSessionStatusAndStartDateTimeLessThanAndEndDateTimeGreaterThan(
                            teacherId,
                            LessonSessionStatus.SCHEDULED,
                            newEndDateTime,
                            newStartDateTime
                    );

        } else {

            hasOverlap = lessonSessionRepository
                    .existsByTeacherAssignment_Teacher_IdAndIdNotAndLessonSessionStatusAndStartDateTimeLessThanAndEndDateTimeGreaterThan(
                            teacherId,
                            excludedLessonSessionId,
                            LessonSessionStatus.SCHEDULED,
                            newEndDateTime,
                            newStartDateTime
                    );
        }

        if (hasOverlap) {
            throw new BusinessException("The classes overlap");
        }
    }

    private LessonSession findLessonSessionById(Long id) {

        return lessonSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson session not found id: " + id
                ));
    }
}
