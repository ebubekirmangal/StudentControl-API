package com.example.security_demo.services.dtos.response.assignment_submission;

import com.example.security_demo.entities.enums.StudentSubmissionStatus;
import com.example.security_demo.entities.enums.TeacherReviewStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssignmentSubmissionResponse {

    private Long id;

    // Enrollment bilgileri
    private Long enrollmentId;
    private Long studentId;
    private String studentName;

    // Assignment bilgileri
    private Long assignmentId;
    private String assignmentTitle;
    private Long courseId;
    private String courseName;
    private Integer maxScore;
    private LocalDateTime deadline;

    // Submission bilgileri
    private String submissionUrl;
    private LocalDateTime submittedAt;

    // Review bilgileri
    private Integer score;
    private String feedback;
    private StudentSubmissionStatus studentStatus;
    private TeacherReviewStatus teacherStatus;
}
