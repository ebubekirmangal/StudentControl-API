package com.example.security_demo.services.dtos.response.course_definition;

import com.example.security_demo.entities.enums.EducationLevel;
import com.example.security_demo.entities.enums.EducationTrack;
import com.example.security_demo.entities.enums.TeachingBranch;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class CourseDefinitionResponse {

    private Long id;

    private String name;

    private String code;

    private String description;

    private TeachingBranch subjectBranch;

    private EducationLevel educationLevel;

    private Integer gradeLevel;

    private Set<EducationTrack> educationTracks;
}
