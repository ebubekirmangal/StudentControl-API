package com.example.security_demo.services.dtos.requests.teacher;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeacherMeUpdateRequest {

    private String firstName;

    private String lastName;

    private String phone;
}
