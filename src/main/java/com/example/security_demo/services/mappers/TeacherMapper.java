package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Student;
import com.example.security_demo.entities.Teacher;
import com.example.security_demo.services.dtos.requests.student.StudentCreateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentUpdateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherCreateRequest;
import com.example.security_demo.services.dtos.requests.teacher.TeacherUpdateRequest;
import com.example.security_demo.services.dtos.response.student.StudentResponse;
import com.example.security_demo.services.dtos.response.teacher.TeacherResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TeacherMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "courseTeachers", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lessonSessions", ignore = true)
    Teacher toEntity(TeacherCreateRequest request);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    TeacherResponse toResponse(Teacher teacher);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "courseTeachers", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lessonSessions", ignore = true)
    void updateEntity(
            TeacherUpdateRequest request,
            @MappingTarget Teacher teacher
    );
}
