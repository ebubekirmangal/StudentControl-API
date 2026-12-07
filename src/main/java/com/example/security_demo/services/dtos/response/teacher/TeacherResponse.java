package com.example.security_demo.services.dtos.response.teacher;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeacherResponse {

    private Long id;

    private Long userId;

    private String firstName;

    private String lastName;

    private String email;

    private String branch;
}
