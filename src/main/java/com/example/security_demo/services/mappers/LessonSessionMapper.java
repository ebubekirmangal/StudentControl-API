package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.LessonSession;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionCreateRequest;
import com.example.security_demo.services.dtos.requests.lesson_session.LessonSessionUpdateRequest;
import com.example.security_demo.services.dtos.response.lesson_session.LessonSessionResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface LessonSessionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "teacherAssignment", ignore = true)
    @Mapping(target = "sessionEnrollments", ignore = true)
    @Mapping(target = "endDateTime", ignore = true)
    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "lessonSessionStatus", ignore = true)
    LessonSession toEntity(LessonSessionCreateRequest request);

    @Mapping(target = "courseId",source = "teacherAssignment.course.id")
    @Mapping(target = "courseName", source = "teacherAssignment.course.courseDefinition.name")
    @Mapping(target = "teacherId", source = "teacherAssignment.teacher.id")
    @Mapping(
            target = "teacherFullName",
            expression = "java(lessonSession.getTeacherAssignment().getTeacher().getUser().getFirstName() + \" \" + lessonSession.getTeacherAssignment().getTeacher().getUser().getLastName())"
    )
    @Mapping(target = "teacherTeachingBranch", source = "teacherAssignment.teacher.teachingBranch")
    LessonSessionResponse toResponse(LessonSession lessonSession);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacherAssignment", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "sessionEnrollments", ignore = true)
    @Mapping(target = "endDateTime", ignore = true)
    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "lessonSessionStatus", ignore = true)
    void updateEntity(LessonSessionUpdateRequest request, @MappingTarget LessonSession lessonSession);
}
