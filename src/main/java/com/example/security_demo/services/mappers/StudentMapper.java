package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Student;
import com.example.security_demo.services.dtos.requests.student.StudentCreateRequest;
import com.example.security_demo.services.dtos.requests.student.StudentUpdateRequest;
import com.example.security_demo.services.dtos.response.student.StudentResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "enrollments", ignore = true)
    @Mapping(target = "submissions", ignore = true)
    Student toEntity(StudentCreateRequest request);

    StudentResponse toResponse(Student student);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(
            StudentUpdateRequest request,
            @MappingTarget Student student
    );
}
