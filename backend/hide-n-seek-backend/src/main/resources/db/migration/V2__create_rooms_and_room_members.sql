CREATE TABLE game_rooms (
    id UUID PRIMARY KEY,
    invite_code VARCHAR(8) NOT NULL,
    host_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    max_players INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_game_rooms_invite_code UNIQUE (invite_code),
    CONSTRAINT fk_game_rooms_host FOREIGN KEY (host_id) REFERENCES users (id),
    CONSTRAINT ck_game_rooms_status CHECK (status IN ('WAITING', 'STARTING', 'IN_PROGRESS', 'CLOSED')),
    CONSTRAINT ck_game_rooms_max_players CHECK (max_players BETWEEN 4 AND 8)
);

CREATE TABLE room_members (
    id UUID PRIMARY KEY,
    room_id UUID NOT NULL,
    user_id UUID NOT NULL,
    ready BOOLEAN NOT NULL DEFAULT FALSE,
    joined_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_room_members_room_user UNIQUE (room_id, user_id),
    CONSTRAINT fk_room_members_room FOREIGN KEY (room_id) REFERENCES game_rooms (id) ON DELETE CASCADE,
    CONSTRAINT fk_room_members_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_room_members_room_id ON room_members (room_id);
