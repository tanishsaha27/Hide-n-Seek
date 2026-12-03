CREATE TABLE catch_tokens (
    id UUID PRIMARY KEY,
    match_id UUID NOT NULL,
    participant_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_catch_tokens_match FOREIGN KEY (match_id) REFERENCES matches (id) ON DELETE CASCADE,
    CONSTRAINT fk_catch_tokens_participant FOREIGN KEY (participant_id) REFERENCES match_participants (id) ON DELETE CASCADE,
    CONSTRAINT uk_catch_tokens_hash UNIQUE (token_hash)
);
CREATE INDEX idx_catch_tokens_match_participant ON catch_tokens (match_id, participant_id);
