package com.example.security_demo.services.dtos.requests.course_definition;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseDefinitionCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String code;

    private String description;
}
