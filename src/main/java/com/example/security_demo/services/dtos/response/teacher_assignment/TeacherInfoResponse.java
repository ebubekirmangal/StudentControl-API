package com.example.security_demo.services.dtos.response.teacher_assignment;

import com.example.security_demo.entities.enums.TeachingBranch;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeacherInfoResponse {

    private Long teacherId;
    private String fullName;
    private TeachingBranch teachingBranch;
}
