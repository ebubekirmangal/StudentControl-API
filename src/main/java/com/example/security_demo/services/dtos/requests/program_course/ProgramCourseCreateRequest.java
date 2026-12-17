package com.example.security_demo.services.dtos.requests.program_course;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProgramCourseCreateRequest {

    @NotNull
    private Long programId;

    @NotNull
    private Long courseDefinitionId;

    private boolean mandatory = true;

    @NotNull
    @Min(1)
    private Integer displayOrder;
}
