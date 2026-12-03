package com.hidenseek.hide_n_seek_backend.match.service;

import com.hidenseek.hide_n_seek_backend.match.entity.GameMatch;
import com.hidenseek.hide_n_seek_backend.match.entity.MatchStatus;
import com.hidenseek.hide_n_seek_backend.match.entity.PlayerRole;
import com.hidenseek.hide_n_seek_backend.room.entity.GameRoom;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class GameMatchTests {
    @Test
    void zoneNeverShrinksBelowConfiguredFinalRadius() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        GameMatch match = new GameMatch(mock(GameRoom.class), now, now.plusSeconds(120), 100);

        match.shrinkZone(80, 0.30);
        assertEquals(80, match.getZoneRadiusMeters());
        match.shrinkZone(80, 0.30);
        assertEquals(80, match.getZoneRadiusMeters());
    }

    @Test
    void finishingStoresWinnerAndEndsPhaseImmediately() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        GameMatch match = new GameMatch(mock(GameRoom.class), now, now.plusSeconds(120), 600);

        match.finish(PlayerRole.SEEKER, now.plusSeconds(30));

        assertEquals(MatchStatus.FINISHED, match.getStatus());
        assertEquals(PlayerRole.SEEKER, match.getWinnerRole());
        assertEquals(now.plusSeconds(30), match.getPhaseEndsAt());
    }
}
