package com.example.security_demo.services.dtos.requests.course_date;

import com.example.security_demo.entities.enums.CourseDateStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CourseDateUpdateRequest {

    private Long teacherId;

    private String title;

    private String description;

    private LocalDateTime startDateTime;

    private LocalDateTime endDateTime;

    private String meetingLink;

    private CourseDateStatus courseDateStatus;
}
