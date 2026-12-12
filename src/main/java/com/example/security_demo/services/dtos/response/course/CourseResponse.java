package com.example.security_demo.services.dtos.response.course;

import com.example.security_demo.entities.enums.CourseType;
import com.example.security_demo.services.dtos.response.teacher_assignment.TeacherInfoResponse;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class CourseResponse {

    private Long id;

    private Long courseDefinitionId;

    private String name;

    private String code;

    private String description;

    private String academicTerm;

    private boolean active;

    private LocalDateTime createdAt;

    private CourseType courseType;

    private Integer maxStudents;

    private List<TeacherInfoResponse> teachers;
}