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
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "lessonSessionStudents", ignore = true)
    LessonSession toEntity(LessonSessionCreateRequest request);

    @Mapping(target = "courseId",source = "course.id")
    @Mapping(target = "courseName", source = "course.courseDefinition.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(
            target = "teacherFullName",
            expression = "java(lessonSession.getTeacher().getUser().getFirstName() + \" \" + lessonSession.getTeacher().getUser().getLastName())"
    )
    @Mapping(target = "teacherBranch", source = "teacher.branch")
    LessonSessionResponse toResponse(LessonSession lessonSession);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lessonSessionStudents", ignore = true)
    void updateEntity(LessonSessionUpdateRequest request, @MappingTarget LessonSession lessonSession);
}
