package com.example.security_demo.services.dtos.requests.teacher;

import com.example.security_demo.entities.enums.TeachingBranch;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeacherUpdateRequest {

    private TeachingBranch teachingBranch;
}
