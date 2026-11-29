package com.hidenseek.hide_n_seek_backend.user.dto;

import java.time.Instant;
import java.util.UUID;

public record UserResponseDTO(

        UUID id,
        String username,
        String email,
        Instant createdAt

) {}