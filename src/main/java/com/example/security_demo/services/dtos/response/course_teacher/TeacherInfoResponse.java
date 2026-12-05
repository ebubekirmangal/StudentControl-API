package com.example.security_demo.services.dtos.response.course_teacher;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeacherInfoResponse {

    private Long teacherId;
    private String fullName;
    private String branch;
}
