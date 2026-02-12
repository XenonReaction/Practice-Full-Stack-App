package com.practice.userservice.controller;

import com.practice.userservice.dto.AuthResponse;
import com.practice.userservice.dto.LoginRequest;
import com.practice.userservice.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        Optional<String> tokenOpt = authService.authenticate(request);

        if (tokenOpt.isEmpty()) {
            return ResponseEntity.status(401).build();
        }

        AuthResponse response = new AuthResponse(tokenOpt.get(), request.getUsername());
        return ResponseEntity.ok(response);
    }
}
