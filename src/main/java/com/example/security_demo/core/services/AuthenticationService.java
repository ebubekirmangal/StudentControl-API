package com.example.security_demo.core.services;

import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.User;
import com.example.security_demo.repositories.UserRepository;
import com.example.security_demo.services.dtos.requests.user.AuthenticationRequest;
import com.example.security_demo.services.dtos.response.user.AuthenticationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    public AuthenticationResponse authenticate(
            AuthenticationRequest request) {
        if(!userRepository.existsByEmail(request.getEmail())){
            throw new ResourceNotFoundException("Email not found");
        }
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        String jwt = jwtService.generateToken(user);

        return AuthenticationResponse.builder()
                .token(jwt)
                .build();
    }
}