package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Program;
import com.example.security_demo.services.dtos.requests.program.ProgramCreateRequest;
import com.example.security_demo.services.dtos.requests.program.ProgramUpdateRequest;
import com.example.security_demo.services.dtos.response.program.ProgramResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProgramMapper {

    ProgramResponse toResponse(Program program);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "programCourses", ignore = true)
    @Mapping(target = "programEnrollments", ignore = true)
    Program toEntity(ProgramCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy =
            NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "programCourses", ignore = true)
    @Mapping(target = "programEnrollments", ignore = true)
    void updateProgram(
            ProgramUpdateRequest request,
            @MappingTarget Program program
    );
}
