package com.hidenseek.hide_n_seek_backend.room.service;

import com.hidenseek.hide_n_seek_backend.room.dto.*;
import com.hidenseek.hide_n_seek_backend.room.entity.*;
import com.hidenseek.hide_n_seek_backend.room.exception.*;
import com.hidenseek.hide_n_seek_backend.room.repository.*;
import com.hidenseek.hide_n_seek_backend.user.entity.User;
import com.hidenseek.hide_n_seek_backend.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class RoomService {
    private final GameRoomRepository roomRepository;
    private final RoomMemberRepository memberRepository;
    private final UserService userService;
    private final InviteCodeGenerator inviteCodeGenerator;

    public RoomService(GameRoomRepository roomRepository, RoomMemberRepository memberRepository, UserService userService, InviteCodeGenerator inviteCodeGenerator) {
        this.roomRepository = roomRepository;
        this.memberRepository = memberRepository;
        this.userService = userService;
        this.inviteCodeGenerator = inviteCodeGenerator;
    }

    @Transactional
    public RoomResponse createRoom(UUID userId, int maxPlayers) {
        User host = userService.getUserById(userId);
        GameRoom room = roomRepository.save(new GameRoom(inviteCodeGenerator.nextAvailableCode(), host, maxPlayers));
        memberRepository.save(new RoomMember(room, host));
        return response(room, memberRepository.findAllByRoomIdOrderByJoinedAtAsc(room.getId()));
    }

    @Transactional
    public RoomResponse joinRoom(UUID userId, String inviteCode) {
        GameRoom room = roomRepository.findByInviteCodeForUpdate(inviteCode.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new RoomNotFoundException("Room not found"));
        if (room.getStatus() != RoomStatus.WAITING)
            throw new RoomConflictException("This room is no longer accepting players");
        if (memberRepository.findByRoomIdAndUserId(room.getId(), userId).isPresent())
            throw new RoomConflictException("You are already in this room");
        if (memberRepository.countByRoomId(room.getId()) >= room.getMaxPlayers())
            throw new RoomConflictException("This room is full");
        memberRepository.save(new RoomMember(room, userService.getUserById(userId)));
        return response(room, memberRepository.findAllByRoomIdOrderByJoinedAtAsc(room.getId()));
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoom(UUID userId, UUID roomId) {
        GameRoom room = roomRepository.findById(roomId).orElseThrow(() -> new RoomNotFoundException("Room not found"));
        ensureMember(roomId, userId);
        return response(room, memberRepository.findAllByRoomIdOrderByJoinedAtAsc(roomId));
    }

    @Transactional
    public RoomResponse setReady(UUID userId, UUID roomId, boolean ready) {
        GameRoom room = roomRepository.findByIdForUpdate(roomId).orElseThrow(() -> new RoomNotFoundException("Room not found"));
        if (room.getStatus() != RoomStatus.WAITING)
            throw new RoomConflictException("Readiness can only be changed while the room is waiting");
        RoomMember member = ensureMember(roomId, userId);
        member.setReady(ready);
        return response(room, memberRepository.findAllByRoomIdOrderByJoinedAtAsc(roomId));
    }

    @Transactional
    public void leaveRoom(UUID userId, UUID roomId) {
        GameRoom room = roomRepository.findByIdForUpdate(roomId).orElseThrow(() -> new RoomNotFoundException("Room not found"));
        if (room.getStatus() != RoomStatus.WAITING)
            throw new RoomConflictException("You cannot leave a room after it has started");
        RoomMember member = ensureMember(roomId, userId);
        List<RoomMember> members = memberRepository.findAllByRoomIdOrderByJoinedAtAsc(roomId);
        memberRepository.delete(member);
        if (room.getHost().getId().equals(userId)) {
            members.stream().filter(existing -> !existing.getUser().getId().equals(userId)).findFirst()
                    .ifPresentOrElse(nextHost -> room.changeHost(nextHost.getUser()), () -> roomRepository.delete(room));
        }
    }

    private RoomMember ensureMember(UUID roomId, UUID userId) {
        return memberRepository.findByRoomIdAndUserId(roomId, userId)
                .orElseThrow(() -> new RoomAccessDeniedException("You are not a member of this room"));
    }

    private RoomResponse response(GameRoom room, List<RoomMember> members) {
        List<RoomMemberResponse> responses = members.stream()
                .map(member -> new RoomMemberResponse(member.getUser().getId(), member.getUser().getUsername(), member.isReady(), member.getJoinedAt())).toList();
        return new RoomResponse(room.getId(), room.getInviteCode(), room.getHost().getId(), room.getStatus(), room.getMaxPlayers(), room.getCreatedAt(), responses);
    }
}
