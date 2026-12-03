package com.hidenseek.hide_n_seek_backend.catching;

import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/matches/{matchId}")
public class CatchController {
    private final CatchService catches;

    public CatchController(CatchService catches) {
        this.catches = catches;
    }

    @PostMapping("/catch-token")
    public ResponseEntity<CatchTokenResponse> create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID matchId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catches.createToken(UUID.fromString(jwt.getSubject()), matchId));
    }

    @PostMapping("/catch/verify")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verify(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID matchId, @Valid @RequestBody VerifyCatchRequest request) {
        catches.verify(UUID.fromString(jwt.getSubject()), matchId, request.token());
    }
}
