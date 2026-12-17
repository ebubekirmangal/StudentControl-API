package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.ProgramEnrollment;
import com.example.security_demo.services.dtos.response.program_enrollment.ProgramEnrollmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProgramEnrollmentMapper {

    @Mapping(source = "student.id", target = "studentId")
    @Mapping(source = "program.id", target = "programId")
    ProgramEnrollmentResponse toResponse(ProgramEnrollment programEnrollment);
}
