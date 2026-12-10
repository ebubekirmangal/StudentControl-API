package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.LessonSession;
import com.example.security_demo.entities.LessonSessionStudent;
import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.entities.enums.AttendanceStatus;
import com.example.security_demo.entities.enums.EnrollmentStatus;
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
    private final LessonSessionStudentRepository lessonSessionStudentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final TeacherAssignmentRepository teacherAssignmentRepository;
    private final LessonSessionMapper lessonSessionMapper;


    @Override
    @Transactional
    public LessonSessionResponse createLessonSession(LessonSessionCreateRequest request) {

        TeacherAssignment teacherAssignment = teacherAssignmentRepository.findById(request.getTeacherAssignmentId())
                .orElseThrow(()-> new ResourceNotFoundException("Teacher assignment not found id :" + request.getTeacherAssignmentId()));

        if(!request.getStartDateTime().isAfter(LocalDateTime.now())){
            throw new BusinessException("Lesson must start in the future");
        }


        LessonSession lessonSession = lessonSessionMapper.toEntity(request);
        lessonSession.setTeacherAssignment(teacherAssignment);

        lessonSession.setEndDateTime(
                request.getStartDateTime()
                        .plusMinutes(request.getLessonDuration().getMinutes()));

        if(lessonSessionRepository
                .existsByTeacherAssignment_Teacher_IdAndStartDateTimeLessThanAndEndDateTimeGreaterThan(
                        teacherAssignment.getTeacher().getId(),
                        lessonSession.getEndDateTime(),
                        request.getStartDateTime())){
            throw new BusinessException("The classes overlap.");
        }

        // 1. Ders oturumunu kaydet
        LessonSession savedLessonSession = lessonSessionRepository.save(lessonSession);

        // 2. İlgili kursun aktif öğrencilerini getir
        Long courseId = teacherAssignment.getCourse().getId();

        List<Enrollment> activeEnrollments =
                enrollmentRepository.findAllByCourse_IdAndEnrollmentStatus(
                        courseId,
                        EnrollmentStatus.ACTIVE
                );

        // 3. Her aktif öğrenci için LessonSessionStudent oluştur
        List<LessonSessionStudent> lessonSessionStudents = activeEnrollments.stream()
                .map(enrollment -> {
                    LessonSessionStudent student = new LessonSessionStudent();

                    student.setLessonSession(savedLessonSession);
                    student.setEnrollment(enrollment);
                    student.setAttendanceStatus(AttendanceStatus.ASSIGNED);

                    return student;
                })
                .toList();

        // 4. Öğrenci atamalarını toplu kaydet
        lessonSessionStudentRepository.saveAll(lessonSessionStudents);

        return lessonSessionMapper.toResponse(savedLessonSession);
    }

    @Override
    @Transactional(readOnly = true)
    public LessonSessionResponse getLessonSessionById(Long id) {

        LessonSession lessonSession = lessonSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson session not found id: " + id
                ));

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
            throw new ResourceNotFoundException(
                    "Course not found id: " + courseId
            );
        }

        return lessonSessionRepository.findAllByTeacherAssignment_Course_Id(courseId)
                .stream()
                .map(lessonSessionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public LessonSessionResponse updateLessonSession(Long id, LessonSessionUpdateRequest request) {

        LessonSession lessonSession = lessonSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson session not found id: " + id
                ));

        TeacherAssignment teacherAssignment = teacherAssignmentRepository
                .findById(request.getTeacherAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher assignment not found id: " + request.getTeacherAssignmentId()
                ));

        if (!request.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Lesson must start in the future");
        }

        LocalDateTime newEndDateTime = request.getStartDateTime()
                .plusMinutes(request.getLessonDuration().getMinutes());

            if (lessonSessionRepository.existsByTeacherAssignment_Teacher_IdAndIdNotAndStartDateTimeLessThanAndEndDateTimeGreaterThan(teacherAssignment.getTeacher().getId(),id,newEndDateTime,request.getStartDateTime())) {
                throw new BusinessException("The classes overlap.");
            }


        lessonSessionMapper.updateEntity(request, lessonSession);
        lessonSession.setTeacherAssignment(teacherAssignment);
        lessonSession.setEndDateTime(newEndDateTime);

        LessonSession updatedLessonSession = lessonSessionRepository.save(lessonSession);

        return lessonSessionMapper.toResponse(updatedLessonSession);
    }

    @Override
    @Transactional
    public void deleteLessonSession(Long id) {

        LessonSession lessonSession = lessonSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson session not found id: " + id
                ));

        lessonSessionRepository.delete(lessonSession);
    }
}
