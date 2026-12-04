package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Course;
import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Course toEntity(CourseCreateRequest request);

    CourseResponse toResponse(Course course);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(CourseUpdateRequest request, @MappingTarget Course course);
}
