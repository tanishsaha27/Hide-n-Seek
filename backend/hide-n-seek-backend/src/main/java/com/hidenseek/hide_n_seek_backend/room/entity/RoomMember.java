package com.hidenseek.hide_n_seek_backend.room.entity;

import com.hidenseek.hide_n_seek_backend.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "room_members")
public class RoomMember {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private GameRoom room;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false)
    private boolean ready;
    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    protected RoomMember() {
    }

    public RoomMember(GameRoom room, User user) {
        this.room = room;
        this.user = user;
    }

    @PrePersist
    protected void onCreate() {
        if (joinedAt == null) joinedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public GameRoom getRoom() {
        return room;
    }

    public User getUser() {
        return user;
    }

    public boolean isReady() {
        return ready;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }
}
