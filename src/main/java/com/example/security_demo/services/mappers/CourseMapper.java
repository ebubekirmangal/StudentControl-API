package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.CourseTeacher;
import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.dtos.response.course_teacher.TeacherInfoResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Course toEntity(CourseCreateRequest request);

    @Mapping(target = "teachers", source = "courseTeachers")
    CourseResponse toResponse(Course course);

    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "branch", source = "teacher.branch")
    @Mapping(
            target = "fullName",
            expression = "java(courseTeacher.getTeacher().getUser().getFirstName() + \" \" + courseTeacher.getTeacher().getUser().getLastName())"
    )
    TeacherInfoResponse toTeacherInfo(CourseTeacher courseTeacher);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "courseDates", ignore = true)
    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "courseResources", ignore = true)
    @Mapping(target = "courseTeachers", ignore = true)
    void updateEntity(CourseUpdateRequest request, @MappingTarget Course course);
}
