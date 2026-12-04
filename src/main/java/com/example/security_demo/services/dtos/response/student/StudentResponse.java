package com.example.security_demo.services.dtos.response.student;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String studentNumber;

    private String phone;

    private String department;
}
