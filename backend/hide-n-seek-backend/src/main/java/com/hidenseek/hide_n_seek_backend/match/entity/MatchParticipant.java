package com.hidenseek.hide_n_seek_backend.match.entity;

import com.hidenseek.hide_n_seek_backend.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "match_participants")
public class MatchParticipant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id")
    private GameMatch match;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlayerRole role;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantStatus status;
    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;
    @Column(name = "disconnected_at")
    private Instant disconnectedAt;
    @Column(name = "caught_at")
    private Instant caughtAt;

    protected MatchParticipant() {
    }

    public MatchParticipant(GameMatch match, User user, PlayerRole role, Instant now) {
        this.match = match;
        this.user = user;
        this.role = role;
        status = ParticipantStatus.ACTIVE;
        joinedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public GameMatch getMatch() {
        return match;
    }

    public User getUser() {
        return user;
    }

    public PlayerRole getRole() {
        return role;
    }

    public ParticipantStatus getStatus() {
        return status;
    }

    public void catchPlayer(Instant now) {
        status = ParticipantStatus.CAUGHT;
        caughtAt = now;
    }

    public void disconnect(Instant now) {
        status = ParticipantStatus.DISCONNECTED;
        disconnectedAt = now;
    }

    public void reconnect() {
        status = ParticipantStatus.ACTIVE;
        disconnectedAt = null;
    }
}
