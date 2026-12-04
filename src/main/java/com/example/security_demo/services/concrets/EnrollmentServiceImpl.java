package com.example.security_demo.services.concrets;

import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.Student;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.repositories.StudentRepository;
import com.example.security_demo.services.abstracts.EnrollmentService;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentCreateRequest;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentUpdateRequest;
import com.example.security_demo.services.dtos.response.enrollment.EnrollmentResponse;
import com.example.security_demo.services.mappers.EnrollmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentMapper enrollmentMapper;


    @Override
    @Transactional
    public EnrollmentResponse enrollStudent(EnrollmentCreateRequest request) {

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (enrollmentRepository.existsByStudent_IdAndCourse_Id(
                request.getStudentId(), request.getCourseId())) {
            throw new RuntimeException("Student is already enrolled in this course");
        }

        Enrollment enrollment=enrollmentMapper.toEntity(request);
        enrollment.setCourse(course);
        enrollment.setStudent(student);

        Enrollment savedEnrollment =enrollmentRepository.save(enrollment);

        return enrollmentMapper.toResponse(savedEnrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentResponse getEnrollmentById(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Enrollment not found"));
        return enrollmentMapper.toResponse(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getAllEnrollments() {

        List<Enrollment> enrollments =enrollmentRepository.findAll();

        List<EnrollmentResponse> responses = enrollments.stream().map(enrollmentMapper::toResponse).toList();
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByStudentId(Long studentId) {

        List<Enrollment> enrollments = enrollmentRepository.findAllByStudent_Id(studentId);

        List<EnrollmentResponse> responses = enrollments.stream().map(enrollmentMapper::toResponse).toList();

        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByCourseId(Long courseId) {

        List<Enrollment> enrollments = enrollmentRepository.findAllByCourse_Id(courseId);

        List<EnrollmentResponse> responses = enrollments.stream().map(enrollmentMapper::toResponse).toList();

        return responses;
    }

    @Override
    @Transactional
    public EnrollmentResponse updateEnrollmentStatus(Long id, EnrollmentUpdateRequest request) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Enrollment not found"));
        enrollmentMapper.updateEnrollmentStatus(request,enrollment);


        return enrollmentMapper.toResponse(enrollment);
    }

    @Override
    @Transactional
    public void deleteEnrollment(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Enrollment not found"));

        enrollmentRepository.delete(enrollment);

    }
}
