package com.example.security_demo.services.dtos.requests.user;

import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {

    private String firstName;

    private String lastName;

    @Email
    private String email;

    private String phone;
}
