package com.hidenseek.hide_n_seek_backend.catching;

import com.hidenseek.hide_n_seek_backend.match.entity.*;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "catch_tokens")
public class CatchToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private GameMatch match;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_id", nullable = false)
    private MatchParticipant participant;
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "used_at")
    private Instant usedAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected CatchToken() {
    }

    public CatchToken(GameMatch match, MatchParticipant participant, String hash, Instant expiresAt, Instant now) {
        this.match = match;
        this.participant = participant;
        tokenHash = hash;
        this.expiresAt = expiresAt;
        createdAt = now;
    }

    public GameMatch getMatch() {
        return match;
    }

    public MatchParticipant getParticipant() {
        return participant;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getUsedAt() {
        return usedAt;
    }

    public void use(Instant now) {
        usedAt = now;
    }
}
