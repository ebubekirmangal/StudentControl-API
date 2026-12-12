package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.TeacherAssignment;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherAssignmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TeacherAssignmentMapper {

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseName", source = "course.courseDefinition.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teachingBranch", source = "teacher.teachingBranch")
    @Mapping(
            target = "teacherName",
            expression = "java(assignment.getTeacher().getUser().getFirstName() + \" \" + assignment.getTeacher().getUser().getLastName())"
    )
    TeacherAssignmentResponse toResponse(TeacherAssignment assignment);
}