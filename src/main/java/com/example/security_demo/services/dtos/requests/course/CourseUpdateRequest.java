package com.example.security_demo.services.dtos.requests.course;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseUpdateRequest {

    private String name;

    private String code;

    private String description;

    private String instructorName;

    private String semester;

    private Boolean active;
}
