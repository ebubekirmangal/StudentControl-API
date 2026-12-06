package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.CourseDate;
import com.example.security_demo.services.dtos.requests.course_date.CourseDateCreateRequest;
import com.example.security_demo.services.dtos.requests.course_date.CourseDateUpdateRequest;
import com.example.security_demo.services.dtos.response.course_date.CourseDateResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CourseDateMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "courseDateStudents", ignore = true)
    CourseDate toEntity(CourseDateCreateRequest request);

    @Mapping(target = "courseId",source = "course.id")
    @Mapping(target = "courseName", source = "course.courseDefinition.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(
            target = "teacherFullName",
            expression = "java(courseDate.getTeacher().getUser().getFirstName() + \" \" + courseDate.getTeacher().getUser().getLastName())"
    )
    @Mapping(target = "teacherBranch", source = "teacher.branch")
    CourseDateResponse toResponse(CourseDate courseDate);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "courseDateStudents", ignore = true)
    void updateEntity(CourseDateUpdateRequest request, @MappingTarget CourseDate courseDate);
}
