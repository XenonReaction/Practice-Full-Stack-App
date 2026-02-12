package com.practice.userservice.service;

import com.practice.userservice.dto.CreateUserRequest;
import com.practice.userservice.model.User;
import org.springframework.lang.NonNull;

import java.util.Optional;

public interface UserService {
    User createUser(CreateUserRequest request);
    Optional<User> getUserById(@NonNull String id);
    Optional<User> getUserByUsername(@NonNull String username);
    Optional<User> getUserByEmail(@NonNull String email);
}
