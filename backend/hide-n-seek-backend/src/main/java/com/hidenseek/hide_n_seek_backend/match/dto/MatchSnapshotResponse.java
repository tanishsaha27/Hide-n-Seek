package com.hidenseek.hide_n_seek_backend.match.dto;

import com.hidenseek.hide_n_seek_backend.match.entity.*;

import java.time.Instant;
import java.util.UUID;

public record MatchSnapshotResponse(UUID matchId, UUID roomId, MatchStatus status, PlayerRole yourRole,
                                    ParticipantStatus yourStatus, Instant phaseEndsAt, double zoneRadiusMeters,
                                    int activePlayers, PlayerRole winnerRole) {
}
