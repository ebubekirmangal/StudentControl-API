package com.example.security_demo.services.dtos.requests.course;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CourseCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String code;

    private String description;

    @NotBlank
    private String instructorName;

    @NotBlank
    private String semester;
}
