package com.hidenseek.hide_n_seek_backend.room.repository;

import com.hidenseek.hide_n_seek_backend.room.entity.RoomMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface RoomMemberRepository extends JpaRepository<RoomMember, UUID> {
    Optional<RoomMember> findByRoomIdAndUserId(UUID roomId, UUID userId);

    List<RoomMember> findAllByRoomIdOrderByJoinedAtAsc(UUID roomId);

    long countByRoomId(UUID roomId);
}
