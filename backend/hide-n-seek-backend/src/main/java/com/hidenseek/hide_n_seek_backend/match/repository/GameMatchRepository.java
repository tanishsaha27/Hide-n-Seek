package com.hidenseek.hide_n_seek_backend.match.repository;

import com.hidenseek.hide_n_seek_backend.match.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.*;

public interface GameMatchRepository extends JpaRepository<GameMatch, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select match from GameMatch match where match.id=:id")
    Optional<GameMatch> findByIdForUpdate(@Param("id") UUID id);

    List<GameMatch> findAllByStatusInAndPhaseEndsAtLessThanEqual(Collection<MatchStatus> statuses, Instant instant);
}
