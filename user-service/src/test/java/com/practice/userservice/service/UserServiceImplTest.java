package com.practice.userservice.service;

import com.practice.userservice.dto.CreateUserRequest;
import com.practice.userservice.model.User;
import com.practice.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private CreateUserRequest createUserRequest;
    private User user;

    @BeforeEach
    void setUp() {
        createUserRequest = new CreateUserRequest();
        createUserRequest.setUsername("testuser");
        createUserRequest.setEmail("test@example.com");
        createUserRequest.setPassword("password123");

        user = new User();
        user.setId("123");
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPasswordHash("hashedPassword");
        user.setRoles(List.of("USER"));
        user.setCreatedAt(Instant.now());
    }

    @Test
    void createUser_ShouldCreateUserWithHashedPassword() {
        // Arrange
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Act
        User result = userService.createUser(createUserRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getEmail()).isEqualTo("test@example.com");
        assertThat(result.getPasswordHash()).isEqualTo("hashedPassword");
        assertThat(result.getRoles()).containsExactly("USER");

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void getUserById_WhenUserExists_ShouldReturnUser() {
        // Arrange
        when(userRepository.findById("123")).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.getUserById("123");

        // Assert
        assertThat(result).isPresent()
                .hasValueSatisfying(u -> {
                    assertThat(u.getId()).isEqualTo("123");
                    assertThat(u.getUsername()).isEqualTo("testuser");
                });

        verify(userRepository).findById("123");
    }

    @Test
    void getUserById_WhenUserDoesNotExist_ShouldReturnEmpty() {
        // Arrange
        when(userRepository.findById("999")).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserById("999");

        // Assert
        assertThat(result).isEmpty();

        verify(userRepository).findById("999");
    }

    @Test
    void getUserByUsername_WhenUserExists_ShouldReturnUser() {
        // Arrange
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.getUserByUsername("testuser");

        // Assert
        assertThat(result).isPresent()
                .hasValueSatisfying(u -> assertThat(u.getUsername()).isEqualTo("testuser"));

        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void getUserByUsername_WhenUserDoesNotExist_ShouldReturnEmpty() {
        // Arrange
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserByUsername("nonexistent");

        // Assert
        assertThat(result).isEmpty();

        verify(userRepository).findByUsername("nonexistent");
    }

    @Test
    void getUserByEmail_WhenUserExists_ShouldReturnUser() {
        // Arrange
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        // Act
        Optional<User> result = userService.getUserByEmail("test@example.com");

        // Assert
        assertThat(result).isPresent()
                .hasValueSatisfying(u -> assertThat(u.getEmail()).isEqualTo("test@example.com"));

        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void getUserByEmail_WhenUserDoesNotExist_ShouldReturnEmpty() {
        // Arrange
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserByEmail("nonexistent@example.com");

        // Assert
        assertThat(result).isEmpty();

        verify(userRepository).findByEmail("nonexistent@example.com");
    }
}
