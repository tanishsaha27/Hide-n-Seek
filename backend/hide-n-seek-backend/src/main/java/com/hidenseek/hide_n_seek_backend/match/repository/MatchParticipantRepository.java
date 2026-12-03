package com.hidenseek.hide_n_seek_backend.match.repository;

import com.hidenseek.hide_n_seek_backend.match.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface MatchParticipantRepository extends JpaRepository<MatchParticipant, UUID> {
    Optional<MatchParticipant> findByMatchIdAndUserId(UUID matchId, UUID userId);

    List<MatchParticipant> findAllByMatchId(UUID matchId);

    long countByMatchIdAndStatus(UUID matchId, ParticipantStatus status);

    long countByMatchIdAndRoleAndStatus(UUID matchId, PlayerRole role, ParticipantStatus status);
}
