package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherAssignmentResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherInfoResponse;

import java.util.List;

public interface TeacherAssignmentService {

    TeacherAssignmentResponse assignTeacherToCourse(Long courseId, Long teacherId);

    void removeTeacherFromCourse(Long courseId, Long teacherId);

    List<TeacherInfoResponse> getTeachersByCourse(Long courseId);

    List<CourseResponse> getCoursesByTeacher(Long teacherId);

}
