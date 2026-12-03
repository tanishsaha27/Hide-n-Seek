package com.hidenseek.hide_n_seek_backend.room.dto;

import jakarta.validation.constraints.*;

public record CreateRoomRequest(
        @Min(value = 4, message = "A room must allow at least 4 players") @Max(value = 8, message = "A room can allow at most 8 players") int maxPlayers) {
}
