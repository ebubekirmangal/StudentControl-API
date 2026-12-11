package com.example.security_demo.services.dtos.response.assignment_submission;

import com.example.security_demo.entities.enums.TeacherReviewStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignmentSubmissionReviewRequest {

    @NotNull
    @PositiveOrZero
    private Integer score;

    @Size(max = 2000)
    private String feedback;

    @NotNull
    private TeacherReviewStatus teacherStatus;
}
