package com.hidenseek.hide_n_seek_backend.auth.dto;

import com.hidenseek.hide_n_seek_backend.user.dto.UserResponseDTO;

public record AuthResponse(

        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponseDTO user

) {}
