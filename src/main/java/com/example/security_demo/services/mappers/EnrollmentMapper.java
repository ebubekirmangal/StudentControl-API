package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentCreateRequest;
import com.example.security_demo.services.dtos.requests.enrollment.EnrollmentUpdateRequest;
import com.example.security_demo.services.dtos.response.enrollment.EnrollmentResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface EnrollmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "programEnrollment", ignore = true)
    @Mapping(target = "sessionEnrollments", ignore = true)
    @Mapping(target = "assignmentSubmissions", ignore = true)
    @Mapping(target = "enrollmentDate", ignore = true)
    @Mapping(target = "enrollmentStatus", ignore = true)
    Enrollment toEntity(EnrollmentCreateRequest request);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(
            target = "studentName",
            expression = "java(enrollment.getStudent().getUser().getFirstName() + \" \" + enrollment.getStudent().getUser().getLastName())"
    )
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseName", source = "course.courseDefinition.name")
    @Mapping(target = "courseDefinitionId", source = "course.courseDefinition.id")
    @Mapping(target = "programEnrollmentId", source = "programEnrollment.id")
    EnrollmentResponse toResponse(Enrollment enrollment);

    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "student", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "programEnrollment", ignore = true)
    @Mapping(target = "sessionEnrollments", ignore = true)
    @Mapping(target = "assignmentSubmissions", ignore = true)
    @Mapping(target = "enrollmentDate", ignore = true)
    void updateEnrollmentStatus(
            EnrollmentUpdateRequest request,
            @MappingTarget Enrollment enrollment
    );
}
