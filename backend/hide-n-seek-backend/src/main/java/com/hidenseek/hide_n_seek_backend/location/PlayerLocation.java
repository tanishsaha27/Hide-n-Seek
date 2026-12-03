package com.hidenseek.hide_n_seek_backend.location;

import java.time.Instant;
import java.util.UUID;

public record PlayerLocation(UUID matchId, UUID userId, double latitude, double longitude, double accuracyMeters,
                             Instant capturedAt, long sequence) {
}
