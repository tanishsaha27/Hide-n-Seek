package com.hidenseek.hide_n_seek_backend.user.controller;

import com.hidenseek.hide_n_seek_backend.user.dto.UserResponseDTO;
import com.hidenseek.hide_n_seek_backend.user.entity.User;
import com.hidenseek.hide_n_seek_backend.user.mapper.UserMapper;
import com.hidenseek.hide_n_seek_backend.user.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        User user = userService.getUserById(userId);

        return ResponseEntity.ok(
                UserMapper.toResponse(user)
        );
    }
}