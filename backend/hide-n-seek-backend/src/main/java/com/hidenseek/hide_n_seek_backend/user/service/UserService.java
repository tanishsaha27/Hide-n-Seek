package com.hidenseek.hide_n_seek_backend.user.service;

import com.hidenseek.hide_n_seek_backend.common.exception.UserAlreadyExistsException;
import com.hidenseek.hide_n_seek_backend.common.exception.InvalidCredentialsException;
import com.hidenseek.hide_n_seek_backend.user.entity.User;
import com.hidenseek.hide_n_seek_backend.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hidenseek.hide_n_seek_backend.common.exception.UserNotFoundException;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(String username,
                             String email,
                             String rawPassword) {

        username = username.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        String hashedPassword = passwordEncoder.encode(rawPassword);

        User user = new User(
                username,
                email,
                hashedPassword
        );

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserById(UUID id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );
    }

    @Transactional(readOnly = true)
    public User authenticateUser(String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return user;
    }
}