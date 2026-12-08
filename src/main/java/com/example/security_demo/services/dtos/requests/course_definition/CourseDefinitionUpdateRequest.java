package com.example.security_demo.services.dtos.requests.course_definition;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseDefinitionUpdateRequest {

    private String name;

    @Pattern(regexp = ".*\\S.*", message = "Code cannot be blank")
    private String code;

    private String description;
}
