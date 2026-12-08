package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherInfoResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "lessonSessions", ignore = true)
    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "courseResources", ignore = true)
    @Mapping(target = "teacherAssignments", ignore = true)
    @Mapping(target = "courseDefinition", ignore = true)
    Course toEntity(CourseCreateRequest request);

    @Mapping(target = "teachers", source = "teacherAssignments")
    @Mapping(target = "courseDefinitionId", source = "courseDefinition.id")
    @Mapping(target = "name", source = "courseDefinition.name")
    @Mapping(target = "code", source = "courseDefinition.code")
    @Mapping(target = "description", source = "courseDefinition.description")
    CourseResponse toResponse(Course course);

    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "branch", source = "teacher.branch")
    @Mapping(
            target = "fullName",
            expression = "java(teacherAssignment.getTeacher().getUser().getFirstName() + \" \" + teacherAssignment.getTeacher().getUser().getLastName())"
    )
    TeacherInfoResponse toTeacherInfo(TeacherAssignment teacherAssignment);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "lessonSessions", ignore = true)
    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "courseDefinition", ignore = true)
    @Mapping(target = "courseResources", ignore = true)
    @Mapping(target = "teacherAssignments", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(CourseUpdateRequest request, @MappingTarget Course course);
}
