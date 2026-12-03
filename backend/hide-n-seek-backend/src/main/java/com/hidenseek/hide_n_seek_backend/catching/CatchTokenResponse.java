package com.hidenseek.hide_n_seek_backend.catching;

import java.time.Instant;

public record CatchTokenResponse(String token, Instant expiresAt) {
}
