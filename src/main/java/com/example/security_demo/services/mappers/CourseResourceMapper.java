package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.CourseResource;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceCreateRequest;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceUpdateRequest;
import com.example.security_demo.services.dtos.response.course_resource.CourseResourceResponse;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CourseResourceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    CourseResource toEntity(CourseResourceCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateEntity(
            CourseResourceUpdateRequest request,
            @MappingTarget CourseResource courseResource
    );

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseName", source = "course.courseDefinition.name")
    CourseResourceResponse toResponse(CourseResource courseResource);

    List<CourseResourceResponse> toResponseList(List<CourseResource> courseResources);
}