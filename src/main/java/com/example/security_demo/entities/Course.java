package com.example.security_demo.entities;

import com.example.security_demo.entities.enums.CourseType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 30)
    private String academicTerm; // Örn: 2026-FALL, 2027-SPRING

    @Column(nullable = false)
    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CourseType courseType;

    private Integer maxStudents;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "course")
    private List<Enrollment> enrollments = new ArrayList<>();


    @OneToMany(mappedBy = "course")
    private List<Assignment> assignments = new ArrayList<>();

    @OneToMany(mappedBy = "course")
    private List<CourseResource> courseResources = new ArrayList<>();

    @OneToMany(mappedBy = "course")
    private List<TeacherAssignment> teacherAssignments = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_definition_id", nullable = false)
    private CourseDefinition courseDefinition;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

