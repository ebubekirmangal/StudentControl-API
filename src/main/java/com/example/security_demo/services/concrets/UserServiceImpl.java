package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.User;
import com.example.security_demo.repositories.UserRepository;
import com.example.security_demo.services.abstracts.UserService;
import com.example.security_demo.services.dtos.requests.user.ChangePasswordRequest;
import com.example.security_demo.services.dtos.requests.user.UserUpdateRequest;
import com.example.security_demo.services.dtos.response.user.UserResponse;
import com.example.security_demo.services.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;



@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getMyProfile() {

        User user = getCurrentUser();

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        requireAdmin();

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        requireAdmin();

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserResponse updateMyProfile(UserUpdateRequest request) {

        User user = getCurrentUser();

        if (request.getEmail() != null
                && !request.getEmail().equals(user.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {

            throw new DuplicateResourceException(
                    "Email already registered");
        }

        userMapper.updateEntity(request, user);

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void changeMyPassword(ChangePasswordRequest request) {

        User user = getCurrentUser();

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new BusinessException(
                    "Current password is incorrect");
        }

        if (!request.getNewPassword().equals(
                request.getConfirmNewPassword())) {

            throw new BusinessException(
                    "New passwords do not match");
        }

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new BusinessException(
                    "New password cannot be the same as current password");
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword()));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {

        requireAdmin();

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getStudent() != null || user.getTeacher() != null) {

            throw new BusinessException(
                    "Cannot delete user with an existing student or teacher profile");
        }

        userRepository.delete(user);
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AccessDeniedException("Authentication required");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    private void requireAdmin() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"))) {
            throw new AccessDeniedException("Admin access required");
        }
    }
}

