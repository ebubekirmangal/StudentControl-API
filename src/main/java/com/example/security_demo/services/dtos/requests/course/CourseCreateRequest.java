package com.example.security_demo.services.dtos.requests.course;

import com.example.security_demo.entities.enums.CourseType;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CourseCreateRequest {

    private Long courseDefinitionId;//from CourseDefinition

    @NotBlank
    private String semester;

    private CourseType courseType;

    private Integer maxStudents;
}
