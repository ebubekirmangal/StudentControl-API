package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.user.ChangePasswordRequest;
import com.example.security_demo.services.dtos.requests.user.UserUpdateRequest;
import com.example.security_demo.services.dtos.response.user.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse getUserById(Long id);

    List<UserResponse> getAllUsers();

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void changePassword(Long id, ChangePasswordRequest request);

    void deleteUser(Long id);
}
