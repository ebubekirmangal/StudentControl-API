package com.example.security_demo.services.dtos.requests.course_definition;

import com.example.security_demo.entities.enums.EducationLevel;
import com.example.security_demo.entities.enums.EducationTrack;
import com.example.security_demo.entities.enums.TeachingBranch;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class CourseDefinitionUpdateRequest {

    private String name;

    @Pattern(
            regexp = ".*\\S.*",
            message = "Code cannot be blank"
    )
    private String code;

    private String description;

    private TeachingBranch subjectBranch;

    private EducationLevel educationLevel;

    @Min(9)
    @Max(12)
    private Integer gradeLevel;

    private Set<EducationTrack> educationTracks;
}
