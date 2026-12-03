package com.hidenseek.hide_n_seek_backend.room.dto;

import jakarta.validation.constraints.*;

public record JoinRoomRequest(
        @NotBlank(message = "Invite code is required") @Pattern(regexp = "[A-Za-z0-9]{6}", message = "Invite code must contain 6 letters or numbers") String inviteCode) {
}
