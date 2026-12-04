package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentCreateRequest;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentUpdateRequest;
import com.example.security_demo.services.dtos.response.enrollment.EnrollmentResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EnrollmentMapper {

    @Mapping(target="id",ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target="enrollmentDate",ignore = true)
    @Mapping(target="enrollmentStatus",ignore = true)
    Enrollment toEntity(EnrollmentCreateRequest request);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "studentName",
            expression = "java(enrollment.getStudent().getFirstName() + \" \" + enrollment.getStudent().getLastName())")
    @Mapping(target = "courseName", source = "course.name")
    EnrollmentResponse toResponse(Enrollment enrollment);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEnrollmentStatus(EnrollmentUpdateRequest request, @MappingTarget Enrollment enrollment);
}
