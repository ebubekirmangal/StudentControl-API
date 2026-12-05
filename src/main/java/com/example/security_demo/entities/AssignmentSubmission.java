package com.example.security_demo.entities;

import com.example.security_demo.entities.enums.StudentSubmissionStatus;
import com.example.security_demo.entities.enums.TeacherReviewStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "assignment_submissions",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"student_id", "assignment_id"}
                )
        })
public class AssignmentSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    private String submissionUrl;

    private LocalDateTime submittedAt;

    private Integer score;

    @Column(length = 2000)
    private String feedback;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StudentSubmissionStatus studentStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeacherReviewStatus teacherStatus;

}
