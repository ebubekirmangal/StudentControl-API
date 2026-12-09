package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.Teacher;
import com.example.security_demo.entities.TeacherAssignment;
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
                .orElseThrow(()-> new ResourceNotFoundException("Course not found id: " + courseId));

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(()->new ResourceNotFoundException("Teacher not found id: " + teacherId));

        if (teacherAssignmentRepository.existsByCourse_IdAndTeacher_Id(courseId, teacherId)) {
            throw new DuplicateResourceException(
                    "Teacher is already assigned to this course"
            );
        }

        TeacherAssignment teacherAssignment = new TeacherAssignment();
        teacherAssignment.setCourse(course);
        teacherAssignment.setTeacher(teacher);

        TeacherAssignment savedTeacherAssignment = teacherAssignmentRepository.save(teacherAssignment);

        return teacherAssignmentMapper.toResponse(savedTeacherAssignment);
    }

    @Override
    @Transactional
    public void removeTeacherFromCourse(Long courseId, Long teacherId) {

        TeacherAssignment teacherAssignment = teacherAssignmentRepository.findByCourse_IdAndTeacher_Id(courseId,teacherId)
                .orElseThrow(()->new ResourceNotFoundException("Teacher assignment not found"));

        teacherAssignmentRepository.delete(teacherAssignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherInfoResponse> getTeachersByCourse(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found id: " + courseId);
        }

        List<TeacherAssignment> teacherAssignments = teacherAssignmentRepository.findAllByCourse_Id(courseId);

        return teacherAssignments.stream().map(courseMapper::toTeacherInfo).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByTeacher(Long teacherId) {

        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher not found id: " + teacherId);
        }

        List<TeacherAssignment> assignments =
                teacherAssignmentRepository.findAllByTeacher_Id(teacherId);

        return assignments.stream().map(assignment-> courseMapper.toResponse(assignment.getCourse())).toList();
    }

}
