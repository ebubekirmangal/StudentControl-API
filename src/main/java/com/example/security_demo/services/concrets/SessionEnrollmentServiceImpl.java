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
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.repositories.LessonSessionRepository;
import com.example.security_demo.repositories.SessionEnrollmentRepository;
import com.example.security_demo.services.abstracts.SessionEnrollmentService;
import com.example.security_demo.services.dtos.response.lesson_session_student.SessionEnrollmentResponse;
import com.example.security_demo.services.mappers.SessionEnrollmentMapper;
import lombok.RequiredArgsConstructor;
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
    private final SessionEnrollmentMapper sessionEnrollmentMapper;

    @Override
    @Transactional
    public SessionEnrollmentResponse create(Long lessonSessionId, Long enrollmentId) {

        // 1. Ders oturumunu bul
        LessonSession lessonSession = lessonSessionRepository.findById(lessonSessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson session not found id: " +lessonSessionId));

        // 2. Öğrenci kurs kaydını bul
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found id :"+ enrollmentId));
        //Ders oturumu SCHEDULED olmalı.
        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException("Only scheduled lessons accept students");
        }
        //Ders henüz başlamamış olmalı.
        if (!lessonSession.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Students cannot be assigned after the lesson starts");
        }

        // 3. Enrollment aktif mi kontrol et
        if (enrollment.getEnrollmentStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessException("Enrollment is not active");
        }

        // 4. İki kaydın Course ID değerleri aynı mı?
        Long lessonCourseId = lessonSession.getTeacherAssignment().getCourse().getId();
        Long enrollmentCourseId = enrollment.getCourse().getId();

        if (!lessonCourseId.equals(enrollmentCourseId)) {
            throw new BusinessException("Student does not belong to this course");
        }

        // 5. Öğrenci zaten atanmış mı?
        if (sessionEnrollmentRepository.existsByLessonSession_IdAndEnrollment_Id(
                lessonSessionId, enrollmentId)) {
            throw new DuplicateResourceException("Student is already assigned to this lesson session");
        }

        // 6. Yeni kayıt oluştur
        SessionEnrollment sessionEnrollment = new SessionEnrollment();

        sessionEnrollment.setLessonSession(lessonSession);
        sessionEnrollment.setEnrollment(enrollment);
        sessionEnrollment.setAttendanceStatus(AttendanceStatus.ASSIGNED);

        // 7. Kaydet ve response döndür
        SessionEnrollment saved = sessionEnrollmentRepository.save(sessionEnrollment);

        return sessionEnrollmentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionEnrollmentResponse getById(Long id) {
        SessionEnrollment sessionEnrollment = sessionEnrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson session student not found id: "+id));

        return sessionEnrollmentMapper.toResponse(sessionEnrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionEnrollmentResponse> getAll() {
        return sessionEnrollmentMapper.toResponseList(
                sessionEnrollmentRepository.findAll()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionEnrollmentResponse> getByLessonSessionId(Long lessonSessionId) {
        return sessionEnrollmentMapper.toResponseList(
                sessionEnrollmentRepository.findAllByLessonSession_Id(lessonSessionId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionEnrollmentResponse> getByEnrollmentId(Long enrollmentId) {
        return sessionEnrollmentMapper.toResponseList(
                sessionEnrollmentRepository.findAllByEnrollment_Id(enrollmentId)
        );
    }

    @Override
    @Transactional
    public SessionEnrollmentResponse updateAttendance(
            Long id,
            AttendanceStatus attendanceStatus) {

        SessionEnrollment sessionEnrollment = sessionEnrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Session enrollment not found id: " + id
                ));

        LessonSession lessonSession = sessionEnrollment.getLessonSession();

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException("Attendance can only be updated for scheduled lessons");
        }

        if (sessionEnrollment.getAttendanceStatus() == AttendanceStatus.CANCELLED) {
            throw new BusinessException("Cancelled assignment cannot be marked");
        }

        if (attendanceStatus == null ||
                attendanceStatus == AttendanceStatus.ASSIGNED ||
                attendanceStatus == AttendanceStatus.CANCELLED) {
            throw new BusinessException("Invalid attendance status");
        }

        sessionEnrollment.setAttendanceStatus(attendanceStatus);
        sessionEnrollment.setMarkedAt(LocalDateTime.now());

        return sessionEnrollmentMapper.toResponse(sessionEnrollment);
    }

    @Override
    @Transactional
    public void cancelAssignment(Long id) {

        SessionEnrollment sessionEnrollment = sessionEnrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Session enrollment not found id: " + id
                ));

        LessonSession lessonSession = sessionEnrollment.getLessonSession();

        if (lessonSession.getLessonSessionStatus() != LessonSessionStatus.SCHEDULED) {
            throw new BusinessException("Only scheduled lessons can be modified");
        }

        if (sessionEnrollment.getAttendanceStatus() != AttendanceStatus.ASSIGNED) {
            throw new BusinessException("Only unmarked assignments can be cancelled");
        }

        sessionEnrollment.setAttendanceStatus(AttendanceStatus.CANCELLED);
    }
}
