package com.example.security_demo.entities;

import com.example.security_demo.entities.enums.EnrollmentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "enrollments"
//        ,uniqueConstraints = {
//                @UniqueConstraint(columnNames = {"student_id", "course_id"})
//        }
)
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_enrollment_id")
    private ProgramEnrollment programEnrollment;

    @OneToMany(mappedBy = "enrollment")
    private List<SessionEnrollment> sessionEnrollments = new ArrayList<>();

    @OneToMany(mappedBy = "enrollment")
    private List<AssignmentSubmission> assignmentSubmissions= new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDate enrollmentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrollmentStatus enrollmentStatus = EnrollmentStatus.ACTIVE;

    @PrePersist
    protected void onCreate() {
        enrollmentDate = LocalDate.now();
    }

}
