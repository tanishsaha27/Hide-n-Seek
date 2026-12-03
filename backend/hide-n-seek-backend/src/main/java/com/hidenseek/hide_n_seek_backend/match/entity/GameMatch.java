package com.hidenseek.hide_n_seek_backend.match.entity;

import com.hidenseek.hide_n_seek_backend.room.entity.GameRoom;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "matches")
public class GameMatch {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id")
    private GameRoom room;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus status;
    @Enumerated(EnumType.STRING)
    @Column(name = "winner_role")
    private PlayerRole winnerRole;
    @Column(name = "started_at", nullable = false)
    private Instant startedAt;
    @Column(name = "phase_started_at", nullable = false)
    private Instant phaseStartedAt;
    @Column(name = "phase_ends_at", nullable = false)
    private Instant phaseEndsAt;
    @Column(name = "zone_radius_meters", nullable = false)
    private double zoneRadiusMeters;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected GameMatch() {
    }

    public GameMatch(GameRoom room, Instant now, Instant hidingEndsAt, double initialRadius) {
        this.room = room;
        status = MatchStatus.HIDING;
        startedAt = now;
        phaseStartedAt = now;
        phaseEndsAt = hidingEndsAt;
        zoneRadiusMeters = initialRadius;
        createdAt = now;
    }

    public UUID getId() {
        return id;
    }

    public GameRoom getRoom() {
        return room;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public PlayerRole getWinnerRole() {
        return winnerRole;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getPhaseEndsAt() {
        return phaseEndsAt;
    }

    public double getZoneRadiusMeters() {
        return zoneRadiusMeters;
    }

    public void beginPhase(MatchStatus next, Instant now, Instant endsAt) {
        status = next;
        phaseStartedAt = now;
        phaseEndsAt = endsAt;
    }

    public void shrinkZone(double finalRadius, double fraction) {
        zoneRadiusMeters = Math.max(finalRadius, zoneRadiusMeters * (1 - fraction));
    }

    public void finish(PlayerRole winner, Instant now) {
        winnerRole = winner;
        status = MatchStatus.FINISHED;
        phaseStartedAt = now;
        phaseEndsAt = now;
    }
}
