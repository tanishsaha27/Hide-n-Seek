CREATE TABLE matches (
    id UUID PRIMARY KEY,
    room_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL,
    winner_role VARCHAR(10),
    started_at TIMESTAMPTZ NOT NULL,
    phase_started_at TIMESTAMPTZ NOT NULL,
    phase_ends_at TIMESTAMPTZ NOT NULL,
    zone_radius_meters DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_matches_room FOREIGN KEY (room_id) REFERENCES game_rooms (id),
    CONSTRAINT ck_matches_status CHECK (status IN ('HIDING', 'HUNTING', 'FINAL_COUNTDOWN', 'PAUSED', 'FINISHED', 'CANCELLED')),
    CONSTRAINT ck_matches_zone_radius CHECK (zone_radius_meters > 0)
);

CREATE TABLE match_participants (
    id UUID PRIMARY KEY,
    match_id UUID NOT NULL,
    user_id UUID NOT NULL,
    role VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    joined_at TIMESTAMPTZ NOT NULL,
    disconnected_at TIMESTAMPTZ,
    caught_at TIMESTAMPTZ,
    CONSTRAINT fk_match_participants_match FOREIGN KEY (match_id) REFERENCES matches (id) ON DELETE CASCADE,
    CONSTRAINT fk_match_participants_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uk_match_participants_match_user UNIQUE (match_id, user_id),
    CONSTRAINT ck_match_participants_role CHECK (role IN ('SEEKER', 'HIDER')),
    CONSTRAINT ck_match_participants_status CHECK (status IN ('ACTIVE', 'CAUGHT', 'DISCONNECTED', 'FORFEITED'))
);

CREATE INDEX idx_matches_room_id ON matches (room_id);
CREATE INDEX idx_match_participants_match_id ON match_participants (match_id);
