package com.practice.userservice.controller;

import com.practice.userservice.dto.AuthResponse;
import com.practice.userservice.dto.LoginRequest;
import com.practice.userservice.model.User;
import com.practice.userservice.service.AuthService;
import com.practice.userservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        Optional<String> tokenOpt = authService.authenticate(request);

        if (tokenOpt.isEmpty()) {
            return ResponseEntity.status(401).build();
        }

        Optional<User> userOpt = userService.getUserByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).build();
        }

        User user = userOpt.get();
        AuthResponse response = new AuthResponse(tokenOpt.get(), user.getUsername(), user.getId());
        return ResponseEntity.ok(response);
    }
}
