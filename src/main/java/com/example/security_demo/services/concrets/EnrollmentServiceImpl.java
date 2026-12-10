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
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentUpdateRequest;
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
    private final LessonSessionStudentRepository lessonSessionStudentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentMapper enrollmentMapper;


    @Override
    @Transactional
    public EnrollmentResponse enrollStudent(EnrollmentCreateRequest request) {

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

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

            List<LessonSessionStudent> assignments = upcomingSessions.stream()
                    .filter(session -> !lessonSessionStudentRepository
                            .existsByLessonSession_IdAndEnrollment_Id(
                                    session.getId(),
                                    savedEnrollment.getId()
                            ))
                    .map(session -> {
                        LessonSessionStudent lessonSessionStudent = new LessonSessionStudent();

                        lessonSessionStudent.setLessonSession(session);
                        lessonSessionStudent.setEnrollment(savedEnrollment);
                        lessonSessionStudent.setAttendanceStatus(AttendanceStatus.ASSIGNED);

                        return lessonSessionStudent;
                    })
                    .toList();

            lessonSessionStudentRepository.saveAll(assignments);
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

    @Override
    @Transactional
    public EnrollmentResponse updateEnrollmentStatus(Long id, EnrollmentUpdateRequest request) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Enrollment not found"));
        enrollmentMapper.updateEnrollmentStatus(request,enrollment);


        return enrollmentMapper.toResponse(enrollment);
    }

    @Override
    @Transactional
    public void deleteEnrollment(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Enrollment not found"));

        enrollmentRepository.delete(enrollment);
//TODO: ilişki kontrollü silme
    }
}
