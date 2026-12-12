package com.example.security_demo.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "program_courses",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"program_id", "course_definition_id"}
                )
        }
)
public class ProgramCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_definition_id", nullable = false)
    private CourseDefinition courseDefinition;

    @Column(nullable = false)
    private boolean mandatory = true;

    @Column(nullable = false)
    private Integer displayOrder;
}
