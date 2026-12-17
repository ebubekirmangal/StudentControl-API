package com.example.security_demo.entities;

import com.example.security_demo.entities.enums.StudentSubmissionStatus;
import com.example.security_demo.entities.enums.TeacherReviewStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "assignment_submissions",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"enrollment_id", "assignment_id"}
                )
        })
public class AssignmentSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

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
    private StudentSubmissionStatus studentStatus = StudentSubmissionStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeacherReviewStatus teacherStatus = TeacherReviewStatus.PENDING;
    //TODO: Maybe future I can added review entity

}
