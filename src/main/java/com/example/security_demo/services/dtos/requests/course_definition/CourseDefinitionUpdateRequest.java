package com.example.security_demo.services.dtos.requests.course_definition;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseDefinitionUpdateRequest {

    private String name;

    private String code;

    private String description;
}
