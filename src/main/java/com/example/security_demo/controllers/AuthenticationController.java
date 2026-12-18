package com.example.security_demo.controllers;

import com.example.security_demo.core.services.AuthenticationService;
import com.example.security_demo.services.dtos.requests.user.AuthenticationRequest;
import com.example.security_demo.services.dtos.response.user.AuthenticationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auths")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public AuthenticationResponse authenticate(
            @Valid @RequestBody  AuthenticationRequest request
    ) {
        return authenticationService.authenticate(request);
    }
}
