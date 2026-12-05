package com.example.security_demo.services.dtos.response.course;

import com.example.security_demo.services.dtos.response.course_teacher.TeacherInfoResponse;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class CourseResponse {

    private Long id;

    private String name;

    private String code;

    private String description;

    private String semester;

    private boolean active;

    private LocalDateTime createdAt;

    private List<TeacherInfoResponse> teachers;
}
