package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.LessonSession;
import com.example.security_demo.entities.LessonSessionStudent;
import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.repositories.LessonSessionRepository;
import com.example.security_demo.repositories.LessonSessionStudentRepository;
import com.example.security_demo.services.abstracts.LessonSessionStudentService;
import com.example.security_demo.services.dtos.response.lesson_session_student.LessonSessionStudentResponse;
import com.example.security_demo.services.mappers.LessonSessionStudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonSessionStudentServiceImpl implements LessonSessionStudentService {

    private final LessonSessionStudentRepository lessonSessionStudentRepository;
    private final LessonSessionRepository lessonSessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonSessionStudentMapper lessonSessionStudentMapper;

    @Override
    @Transactional
    public LessonSessionStudentResponse create(Long lessonSessionId, Long enrollmentId) {

        // 1. Ders oturumunu bul
        LessonSession lessonSession = lessonSessionRepository.findById(lessonSessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson session not found id: " +lessonSessionId));

        // 2. Öğrenci kurs kaydını bul
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found id :"+ enrollmentId));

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
        if (lessonSessionStudentRepository.existsByLessonSession_IdAndEnrollment_Id(
                lessonSessionId, enrollmentId)) {
            throw new DuplicateResourceException("Student is already assigned to this lesson session");
        }

        // 6. Yeni kayıt oluştur
        LessonSessionStudent lessonSessionStudent = new LessonSessionStudent();

        lessonSessionStudent.setLessonSession(lessonSession);
        lessonSessionStudent.setEnrollment(enrollment);
        lessonSessionStudent.setAttendanceStatus(AttendanceStatus.ASSIGNED);

        // 7. Kaydet ve response döndür
        LessonSessionStudent saved = lessonSessionStudentRepository.save(lessonSessionStudent);

        return lessonSessionStudentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LessonSessionStudentResponse getById(Long id) {
        LessonSessionStudent lessonSessionStudent = lessonSessionStudentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson session student not found id: "+id));

        return lessonSessionStudentMapper.toResponse(lessonSessionStudent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonSessionStudentResponse> getAll() {
        return lessonSessionStudentMapper.toResponseList(
                lessonSessionStudentRepository.findAll()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonSessionStudentResponse> getByLessonSessionId(Long lessonSessionId) {
        return lessonSessionStudentMapper.toResponseList(
                lessonSessionStudentRepository.findAllByLessonSession_Id(lessonSessionId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonSessionStudentResponse> getByEnrollmentId(Long enrollmentId) {
        return lessonSessionStudentMapper.toResponseList(
                lessonSessionStudentRepository.findAllByEnrollment_Id(enrollmentId)
        );
    }

    @Override
    @Transactional
    public LessonSessionStudentResponse updateAttendance(Long id, AttendanceStatus attendanceStatus) {

        LessonSessionStudent lessonSessionStudent = lessonSessionStudentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson session student not found id: "+id));

        lessonSessionStudent.setAttendanceStatus(attendanceStatus);
        lessonSessionStudent.setMarkedAt(LocalDateTime.now());

        LessonSessionStudent updated = lessonSessionStudentRepository.save(lessonSessionStudent);

        return lessonSessionStudentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        LessonSessionStudent lessonSessionStudent = lessonSessionStudentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson session student not found id: " +id));

        lessonSessionStudentRepository.delete(lessonSessionStudent);
    }
}
