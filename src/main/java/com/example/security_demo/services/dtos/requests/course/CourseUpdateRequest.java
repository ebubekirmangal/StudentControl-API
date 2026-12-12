package com.example.security_demo.services.dtos.requests.course;

import com.example.security_demo.entities.enums.CourseType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseUpdateRequest {

    @Pattern(
            regexp = ".*\\S.*",
            message = "Academic term cannot be blank"
    )
    private String academicTerm;

    private Boolean active;

    private CourseType courseType;

    @Min(1)
    private Integer maxStudents;
}
