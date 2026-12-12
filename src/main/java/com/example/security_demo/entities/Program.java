package com.example.security_demo.entities;

import com.example.security_demo.entities.enums.EducationTrack;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "programs")
public class Program {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EducationTrack educationTrack;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "program")
    private List<ProgramCourse> programCourses = new ArrayList<>();

    @OneToMany(mappedBy = "program")
    private List<ProgramEnrollment> programEnrollments = new ArrayList<>();
}
