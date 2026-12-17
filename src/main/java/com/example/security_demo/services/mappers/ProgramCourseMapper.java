package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.ProgramCourse;
import com.example.security_demo.services.dtos.requests.program_course.ProgramCourseCreateRequest;
import com.example.security_demo.services.dtos.requests.program_course.ProgramCourseUpdateRequest;
import com.example.security_demo.services.dtos.response.program_course.ProgramCourseResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProgramCourseMapper {

    @Mapping(source = "program.id", target = "programId")
    @Mapping(source = "courseDefinition.id", target = "courseDefinitionId")
    ProgramCourseResponse toResponse(ProgramCourse programCourse);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "program", ignore = true)
    @Mapping(target = "courseDefinition", ignore = true)
    @Mapping(target = "active", ignore = true)
    ProgramCourse toEntity(ProgramCourseCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy =
            NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "program", ignore = true)
    @Mapping(target = "courseDefinition", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateProgramCourse(
            ProgramCourseUpdateRequest request,
            @MappingTarget ProgramCourse programCourse
    );
}
