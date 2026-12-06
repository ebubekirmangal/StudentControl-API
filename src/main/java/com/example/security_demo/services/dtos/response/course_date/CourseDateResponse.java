package com.example.security_demo.services.dtos.response.course_date;

import com.example.security_demo.entities.enums.CourseDateStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CourseDateResponse {

    private Long id;

    private Long courseId;
    private String courseName;

    private Long teacherId;
    private String teacherFullName;
    private String teacherBranch;

    private String title;

    private String description;

    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    private String meetingLink;

    private LocalDateTime createdAt;

    private CourseDateStatus courseDateStatus;

}
