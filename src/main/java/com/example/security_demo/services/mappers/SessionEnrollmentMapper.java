package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.SessionEnrollment;
import com.example.security_demo.services.dtos.response.lesson_session_student.SessionEnrollmentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SessionEnrollmentMapper {

    @Mapping(target = "lessonSessionId", source = "lessonSession.id")
    @Mapping(target = "enrollmentId", source = "enrollment.id")
    @Mapping(target = "studentId", source = "enrollment.student.id")
    @Mapping(
            target = "studentName",
            expression = "java(sessionEnrollment.getEnrollment().getStudent().getUser().getFirstName() + \" \" + sessionEnrollment.getEnrollment().getStudent().getUser().getLastName())"
    )
    @Mapping(
            target = "studentEmail",
            source = "enrollment.student.user.email"
    )
    SessionEnrollmentResponse toResponse(
            SessionEnrollment sessionEnrollment
    );

    List<SessionEnrollmentResponse> toResponseList(
            List<SessionEnrollment> sessionEnrollments
    );
}
