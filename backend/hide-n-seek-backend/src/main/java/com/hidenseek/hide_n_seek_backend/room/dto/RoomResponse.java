package com.hidenseek.hide_n_seek_backend.room.dto;

import com.hidenseek.hide_n_seek_backend.room.entity.RoomStatus;

import java.time.Instant;
import java.util.*;

public record RoomResponse(UUID id, String inviteCode, UUID hostUserId, RoomStatus status, int maxPlayers,
                           Instant createdAt, List<RoomMemberResponse> members) {
}
