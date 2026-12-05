package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.dtos.response.course_teacher.CourseTeacherResponse;
import com.example.security_demo.services.dtos.response.course_teacher.TeacherInfoResponse;

import java.util.List;

public interface CourseTeacherService {

    CourseTeacherResponse assignTeacherToCourse(Long courseId, Long teacherId);

    void removeTeacherFromCourse(Long courseId, Long teacherId);

    List<TeacherInfoResponse> getTeachersByCourse(Long courseId);

    List<CourseResponse> getCoursesByTeacher(Long teacherId);
}
