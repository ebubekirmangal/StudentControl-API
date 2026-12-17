package com.example.security_demo.services.dtos.requests.program_course;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProgramCourseUpdateRequest {

    @NotNull
    private Boolean mandatory;

    @NotNull
    @Min(1)
    private Integer displayOrder;
}
