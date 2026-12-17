package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.Teacher;
import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.entities.enums.TeacherAssignmentStatus;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.repositories.TeacherAssignmentRepository;
import com.example.security_demo.repositories.TeacherRepository;
import com.example.security_demo.services.abstracts.TeacherAssignmentService;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherAssignmentResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherInfoResponse;
import com.example.security_demo.services.mappers.CourseMapper;
import com.example.security_demo.services.mappers.TeacherAssignmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherAssignmentServiceImpl implements TeacherAssignmentService {

    private final TeacherAssignmentRepository teacherAssignmentRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherAssignmentMapper teacherAssignmentMapper;
    private final CourseMapper courseMapper;

    @Override
    @Transactional
    public TeacherAssignmentResponse assignTeacherToCourse(Long courseId, Long teacherId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found id: " + courseId));

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found id: " + teacherId));

        // Ders aktif mi?
        if (!course.isActive()) {
            throw new IllegalStateException("Course is not active");
        }

        // Öğretmen aktif mi?
        if (!teacher.getUser().isEnabled()) {
            throw new IllegalStateException("Teacher is not active");
        }

        // Öğretmenin branşı dersin branşıyla uyuşuyor mu?
        if (teacher.getTeachingBranch() !=
                course.getCourseDefinition().getSubjectBranch()) {
            throw new IllegalStateException(
                    "Teacher branch does not match course subject branch");
        }

        // Dersin zaten aktif bir öğretmeni var mı?
        if (teacherAssignmentRepository.existsByCourse_IdAndStatus(
                courseId, TeacherAssignmentStatus.ACTIVE)) {
            throw new DuplicateResourceException(
                    "Course already has an active teacher");
        }

        TeacherAssignment teacherAssignment = new TeacherAssignment();
        teacherAssignment.setCourse(course);
        teacherAssignment.setTeacher(teacher);
        teacherAssignment.setStatus(TeacherAssignmentStatus.ACTIVE);

        TeacherAssignment savedTeacherAssignment =
                teacherAssignmentRepository.save(teacherAssignment);

        return teacherAssignmentMapper.toResponse(savedTeacherAssignment);
    }

    @Override
    @Transactional
    public void removeTeacherFromCourse(Long courseId, Long teacherId) {

        TeacherAssignment teacherAssignment =
                teacherAssignmentRepository
                        .findByCourse_IdAndTeacher_IdAndStatus(
                                courseId,
                                teacherId,
                                TeacherAssignmentStatus.ACTIVE)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Active teacher assignment not found"));

        teacherAssignment.setStatus(TeacherAssignmentStatus.ENDED);
        teacherAssignment.setEndedAt(LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherInfoResponse> getTeachersByCourse(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException(
                    "Course not found id: " + courseId);
        }

        List<TeacherAssignment> teacherAssignments =
                teacherAssignmentRepository.findAllByCourse_IdAndStatus(
                        courseId, TeacherAssignmentStatus.ACTIVE);

        return teacherAssignments.stream()
                .map(courseMapper::toTeacherInfo)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByTeacher(Long teacherId) {

        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException(
                    "Teacher not found id: " + teacherId);
        }

        List<TeacherAssignment> assignments =
                teacherAssignmentRepository.findAllByTeacher_IdAndStatus(
                        teacherId, TeacherAssignmentStatus.ACTIVE);

        return assignments.stream()
                .map(assignment -> courseMapper.toResponse(assignment.getCourse()))
                .toList();
    }

}
