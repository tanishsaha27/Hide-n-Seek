package com.hidenseek.hide_n_seek_backend.room.entity;

import com.hidenseek.hide_n_seek_backend.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "game_rooms")
public class GameRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "invite_code", nullable = false, unique = true, length = 8)
    private String inviteCode;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "host_id", nullable = false)
    private User host;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomStatus status;
    @Column(name = "max_players", nullable = false)
    private int maxPlayers;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @OneToMany(mappedBy = "room")
    private List<RoomMember> members = new ArrayList<>();

    protected GameRoom() {
    }

    public GameRoom(String inviteCode, User host, int maxPlayers) {
        this.inviteCode = inviteCode;
        this.host = host;
        this.maxPlayers = maxPlayers;
        this.status = RoomStatus.WAITING;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public User getHost() {
        return host;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<RoomMember> getMembers() {
        return members;
    }

    public void changeHost(User host) {
        this.host = host;
    }

    public void start() {
        this.status = RoomStatus.IN_PROGRESS;
    }
}
