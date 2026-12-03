package com.hidenseek.hide_n_seek_backend.room.dto;

import java.time.Instant;
import java.util.UUID;

public record RoomMemberResponse(UUID userId, String username, boolean ready, Instant joinedAt) {
}
