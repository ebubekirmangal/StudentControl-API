package com.example.security_demo.services.concrets;

import com.example.security_demo.services.abstracts.TeacherAssignmentService;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherAssignmentResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherInfoResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherAssignmentServiceImpl implements TeacherAssignmentService {
    @Override
    public TeacherAssignmentResponse assignTeacherToCourse(Long courseId, Long teacherId) {
        return null;
    }

    @Override
    public void removeTeacherFromCourse(Long courseId, Long teacherId) {

    }

    @Override
    public List<TeacherInfoResponse> getTeachersByCourse(Long courseId) {
        return List.of();
    }

    @Override
    public List<CourseResponse> getCoursesByTeacher(Long teacherId) {
        return List.of();
    }
}
