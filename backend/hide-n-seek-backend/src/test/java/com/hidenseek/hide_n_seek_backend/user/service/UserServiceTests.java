package com.hidenseek.hide_n_seek_backend.user.service;

import com.hidenseek.hide_n_seek_backend.common.exception.InvalidCredentialsException;
import com.hidenseek.hide_n_seek_backend.common.exception.UserAlreadyExistsException;
import com.hidenseek.hide_n_seek_backend.user.entity.User;
import com.hidenseek.hide_n_seek_backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registersUserWithNormalizedEmailAndEncodedPassword() {
        when(userRepository.existsByEmail("player@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("player-one")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.registerUser(
                " player-one ",
                " Player@Example.com ",
                "password123"
        );

        assertEquals("player-one", saved.getUsername());
        assertEquals("player@example.com", saved.getEmail());
        assertEquals("encoded-password", saved.getPasswordHash());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void rejectsDuplicateEmail() {
        when(userRepository.existsByEmail("player@example.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class,
                () -> userService.registerUser(
                        "player-one",
                        "player@example.com",
                        "password123"
                ));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsDuplicateUsername() {
        when(userRepository.existsByEmail("player@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("player-one")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class,
                () -> userService.registerUser(
                        "player-one",
                        "player@example.com",
                        "password123"
                ));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void authenticatesWithNormalizedEmailAndMatchingPassword() {
        User user = new User("player-one", "player@example.com", "encoded-password");
        when(userRepository.findByEmail("player@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password"))
                .thenReturn(true);

        assertSame(user, userService.authenticateUser(
                " Player@Example.com ",
                "password123"
        ));
    }

    @Test
    void rejectsIncorrectPassword() {
        User user = new User("player-one", "player@example.com", "encoded-password");
        when(userRepository.findByEmail("player@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("incorrect", "encoded-password"))
                .thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> userService.authenticateUser(
                        "player@example.com",
                        "incorrect"
                ));
    }

    @Test
    void rejectsUnknownLoginEmail() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> userService.authenticateUser(
                        "unknown@example.com",
                        "password123"
                ));

        verifyNoInteractions(passwordEncoder);
    }
}
