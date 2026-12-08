package com.example.security_demo.services.dtos.response.user;

import com.example.security_demo.entities.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private Role role;

    private boolean enabled;
}
