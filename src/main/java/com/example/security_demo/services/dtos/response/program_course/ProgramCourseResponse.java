package com.example.security_demo.services.dtos.response.program_course;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProgramCourseResponse {

    private Long id;
    private Long programId;
    private Long courseDefinitionId;
    private boolean mandatory;
    private Integer displayOrder;
    private boolean active;
}
