package com.hidenseek.hide_n_seek_backend.auth.controller;

import com.hidenseek.hide_n_seek_backend.user.dto.UserRegistrationRequest;
import com.hidenseek.hide_n_seek_backend.user.dto.UserResponseDTO;
import com.hidenseek.hide_n_seek_backend.user.entity.User;
import com.hidenseek.hide_n_seek_backend.user.mapper.UserMapper;
import com.hidenseek.hide_n_seek_backend.user.service.UserService;
import com.hidenseek.hide_n_seek_backend.auth.dto.AuthResponse;
import com.hidenseek.hide_n_seek_backend.auth.dto.LoginRequest;
import com.hidenseek.hide_n_seek_backend.auth.service.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(
            @Valid @RequestBody UserRegistrationRequest request) {

        User user = userService.registerUser(
                request.username(),
                request.email(),
                request.password()
        );

        UserResponseDTO response = UserMapper.toResponse(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        User user = userService.authenticateUser(
                request.email(),
                request.password()
        );

        AuthResponse response = new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationSeconds(),
                UserMapper.toResponse(user)
        );

        return ResponseEntity.ok(response);
    }
}