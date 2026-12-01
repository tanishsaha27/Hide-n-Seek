package com.hidenseek.hide_n_seek_backend.room.controller;

import com.hidenseek.hide_n_seek_backend.room.dto.*;
import com.hidenseek.hide_n_seek_backend.room.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {
    private final RoomService roomService;
    public RoomController(RoomService roomService) { this.roomService = roomService; }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateRoomRequest request) {
        RoomResponse room = roomService.createRoom(userId(jwt), request.maxPlayers());
        return ResponseEntity.created(URI.create("/api/v1/rooms/" + room.id())).body(room);
    }

    @PostMapping("/join")
    public ResponseEntity<RoomResponse> joinRoom(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody JoinRoomRequest request) {
        return ResponseEntity.ok(roomService.joinRoom(userId(jwt), request.inviteCode()));
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<RoomResponse> getRoom(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID roomId) {
        return ResponseEntity.ok(roomService.getRoom(userId(jwt), roomId));
    }

    @PostMapping("/{roomId}/ready")
    public ResponseEntity<RoomResponse> setReady(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID roomId, @RequestBody SetReadyRequest request) {
        return ResponseEntity.ok(roomService.setReady(userId(jwt), roomId, request.ready()));
    }

    @PostMapping("/{roomId}/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveRoom(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID roomId) {
        roomService.leaveRoom(userId(jwt), roomId);
    }

    private UUID userId(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
}
