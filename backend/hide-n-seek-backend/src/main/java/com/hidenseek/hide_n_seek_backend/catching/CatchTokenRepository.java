package com.hidenseek.hide_n_seek_backend.catching;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface CatchTokenRepository extends JpaRepository<CatchToken, UUID> {
    Optional<CatchToken> findByTokenHash(String hash);
}
