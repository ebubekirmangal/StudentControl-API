package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.Assignment;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment.AssignmentUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment.AssignmentResponse;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AssignmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "lessonSession", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "submissions", ignore = true)
    @Mapping(target = "assignmentStatus", ignore = true)
    Assignment toEntity(AssignmentCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "lessonSession", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "submissions", ignore = true)
    @Mapping(target = "assignmentStatus", ignore = true)
    void updateEntity(
            AssignmentUpdateRequest request,
            @MappingTarget Assignment assignment
    );

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseName", source = "course.courseDefinition.name")
    @Mapping(target = "lessonSessionId", source = "lessonSession.id")
    @Mapping(target = "lessonSessionTitle", source = "lessonSession.title")
    AssignmentResponse toResponse(Assignment assignment);

    List<AssignmentResponse> toResponseList(List<Assignment> assignments);
}
