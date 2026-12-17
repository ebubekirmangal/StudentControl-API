package com.example.security_demo.entities;

import com.example.security_demo.entities.enums.EducationLevel;
import com.example.security_demo.entities.enums.EducationTrack;
import com.example.security_demo.entities.enums.TeachingBranch;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "course_definitions")
public class CourseDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String code;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeachingBranch subjectBranch;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EducationLevel educationLevel;

    private Integer gradeLevel;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "courseDefinition")
    private List<ProgramCourse> programCourses = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
            name = "course_definition_education_tracks",
            joinColumns = @JoinColumn(name = "course_definition_id")
    )
    @Column(name = "education_track")
    @Enumerated(EnumType.STRING)
    private Set<EducationTrack> educationTracks = new HashSet<>();

    @OneToMany(mappedBy = "courseDefinition")
    private List<Course> courses= new ArrayList<>();
}
