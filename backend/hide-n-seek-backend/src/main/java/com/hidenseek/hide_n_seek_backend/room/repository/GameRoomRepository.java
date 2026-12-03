package com.hidenseek.hide_n_seek_backend.room.repository;

import com.hidenseek.hide_n_seek_backend.room.entity.GameRoom;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface GameRoomRepository extends JpaRepository<GameRoom, UUID> {
    boolean existsByInviteCode(String inviteCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select room from GameRoom room where room.id = :roomId")
    Optional<GameRoom> findByIdForUpdate(@Param("roomId") UUID roomId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select room from GameRoom room where room.inviteCode = :inviteCode")
    Optional<GameRoom> findByInviteCodeForUpdate(@Param("inviteCode") String inviteCode);
}
