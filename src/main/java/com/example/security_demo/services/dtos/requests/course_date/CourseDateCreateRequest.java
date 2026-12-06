package com.example.security_demo.services.dtos.requests.course_date;

import com.example.security_demo.entities.enums.CourseDateStatus;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CourseDateCreateRequest {

    @NotNull
    private Long courseId;

    @NotNull
    private Long teacherId;

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private LocalDateTime startDateTime;

    @NotNull
    private LocalDateTime endDateTime;

    private String meetingLink;

}
