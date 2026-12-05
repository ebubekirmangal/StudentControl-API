package com.example.security_demo.services.dtos.requests.course;

import com.example.security_demo.entities.enums.CourseType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseUpdateRequest {

    private String semester;

    private Boolean active;

    private CourseType courseType;

    private Integer maxStudents;
}
