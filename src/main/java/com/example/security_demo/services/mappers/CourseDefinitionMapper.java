package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.CourseDefinition;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionCreateRequest;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionUpdateRequest;
import com.example.security_demo.services.dtos.response.course_definition.CourseDefinitionResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface CourseDefinitionMapper {

    CourseDefinition toEntity(CourseDefinitionCreateRequest request);

    CourseDefinitionResponse toResponse(CourseDefinition courseDefinition);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(CourseDefinitionUpdateRequest request, @MappingTarget CourseDefinition courseDefinition);
}
