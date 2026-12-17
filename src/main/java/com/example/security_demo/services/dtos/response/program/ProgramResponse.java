package com.example.security_demo.services.dtos.response.program;

import com.example.security_demo.entities.enums.EducationTrack;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProgramResponse {

    private Long id;
    private String name;
    private String description;
    private EducationTrack educationTrack;
    private boolean active;
}
