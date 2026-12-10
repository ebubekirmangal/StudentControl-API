package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.LessonSessionStudent;
import com.example.security_demo.services.dtos.response.lesson_session_student.LessonSessionStudentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LessonSessionStudentMapper {

    @Mapping(target = "lessonSessionId", source = "lessonSession.id")
    @Mapping(target = "enrollmentId", source = "enrollment.id")
    @Mapping(target = "studentId", source = "enrollment.student.id")
    @Mapping(
            target = "studentName",
            expression = "java(lessonSessionStudent.getEnrollment().getStudent().getUser().getFirstName() + \" \" + lessonSessionStudent.getEnrollment().getStudent().getUser().getLastName())"
    )
    @Mapping(
            target = "studentEmail",
            source = "enrollment.student.user.email"
    )
    LessonSessionStudentResponse toResponse(
            LessonSessionStudent lessonSessionStudent
    );

    List<LessonSessionStudentResponse> toResponseList(
            List<LessonSessionStudent> lessonSessionStudents
    );
}
