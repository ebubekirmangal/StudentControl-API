package com.example.security_demo.services.dtos.requests.course;

import com.example.security_demo.entities.enums.CourseType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseCreateRequest {

    @NotNull
    private Long courseDefinitionId;

    @NotBlank
    private String academicTerm;

    @NotNull
    private CourseType courseType;

    @NotNull
    @Min(1)
    private Integer maxStudents;
}
