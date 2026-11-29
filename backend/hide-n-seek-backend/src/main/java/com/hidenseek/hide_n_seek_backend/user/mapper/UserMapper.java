package com.hidenseek.hide_n_seek_backend.user.mapper;

import com.hidenseek.hide_n_seek_backend.user.dto.UserResponseDTO;
import com.hidenseek.hide_n_seek_backend.user.entity.User;

public class UserMapper {

    private UserMapper() {
        // Utility class
    }

    public static UserResponseDTO toResponse(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}