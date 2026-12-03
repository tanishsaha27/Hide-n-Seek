package com.hidenseek.hide_n_seek_backend.match.controller;

import com.hidenseek.hide_n_seek_backend.match.dto.MatchSnapshotResponse;
import com.hidenseek.hide_n_seek_backend.match.service.MatchService;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class MatchController {
    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/rooms/{roomId}/start")
    public ResponseEntity<MatchSnapshotResponse> start(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID roomId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matchService.start(UUID.fromString(jwt.getSubject()), roomId));
    }

    @GetMapping("/matches/{matchId}")
    public ResponseEntity<MatchSnapshotResponse> snapshot(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID matchId) {
        return ResponseEntity.ok(matchService.snapshot(UUID.fromString(jwt.getSubject()), matchId));
    }
}
