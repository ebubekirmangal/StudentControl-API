package com.example.security_demo.services.dtos.requests.course_definition;

import com.example.security_demo.entities.enums.EducationLevel;
import com.example.security_demo.entities.enums.EducationTrack;
import com.example.security_demo.entities.enums.TeachingBranch;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class CourseDefinitionCreateRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String code;

    private String description;

    @NotNull
    private TeachingBranch subjectBranch;

    @NotNull
    private EducationLevel educationLevel;

    @Min(9)
    @Max(12)
    private Integer gradeLevel;

    @NotEmpty
    private Set<EducationTrack> educationTracks;
}
