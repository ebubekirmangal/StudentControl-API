package com.example.security_demo.services.dtos.response.course_definition;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseDefinitionResponse {

    private Long id;

    private String name;

    private String code;

    private String description;
}
