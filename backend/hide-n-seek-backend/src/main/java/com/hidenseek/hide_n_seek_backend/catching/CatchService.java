package com.hidenseek.hide_n_seek_backend.catching;

import com.hidenseek.hide_n_seek_backend.config.GameProperties;
import com.hidenseek.hide_n_seek_backend.location.*;
import com.hidenseek.hide_n_seek_backend.match.entity.*;
import com.hidenseek.hide_n_seek_backend.match.exception.*;
import com.hidenseek.hide_n_seek_backend.match.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

@Service
public class CatchService {
    private final CatchTokenRepository tokens;
    private final GameMatchRepository matches;
    private final MatchParticipantRepository participants;
    private final LocationService locations;
    private final GameProperties rules;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public CatchService(CatchTokenRepository tokens, GameMatchRepository matches, MatchParticipantRepository participants, LocationService locations, GameProperties rules, Clock clock) {
        this.tokens = tokens;
        this.matches = matches;
        this.participants = participants;
        this.locations = locations;
        this.rules = rules;
        this.clock = clock;
    }

    @Transactional
    public CatchTokenResponse createToken(UUID userId, UUID matchId) {
        MatchParticipant participant = participants.findByMatchIdAndUserId(matchId, userId).orElseThrow(() -> new MatchAccessDeniedException("You are not a participant in this match"));
        GameMatch match = matches.findById(matchId).orElseThrow(() -> new MatchNotFoundException("Match not found"));
        if (match.getStatus() != MatchStatus.HUNTING || participant.getRole() != PlayerRole.HIDER || participant.getStatus() != ParticipantStatus.ACTIVE)
            throw new MatchConflictException("Only an active hider may create a catch token during the hunt");
        String token = randomToken();
        Instant now = clock.instant();
        Instant expiry = now.plusSeconds(30);
        tokens.save(new CatchToken(match, participant, hash(token), expiry, now));
        return new CatchTokenResponse(token, expiry);
    }

    @Transactional
    public void verify(UUID seekerId, UUID matchId, String rawToken) {
        CatchToken token = tokens.findByTokenHash(hash(rawToken)).orElseThrow(() -> new MatchConflictException("Catch token is invalid"));
        Instant now = clock.instant();
        if (!token.getMatch().getId().equals(matchId) || token.getUsedAt() != null || !token.getExpiresAt().isAfter(now))
            throw new MatchConflictException("Catch token is expired or already used");
        MatchParticipant seeker = participants.findByMatchIdAndUserId(matchId, seekerId).orElseThrow(() -> new MatchAccessDeniedException("You are not a participant in this match"));
        MatchParticipant hider = token.getParticipant();
        if (seeker.getRole() != PlayerRole.SEEKER || seeker.getStatus() != ParticipantStatus.ACTIVE || hider.getStatus() != ParticipantStatus.ACTIVE)
            throw new MatchConflictException("Catch cannot be verified for these player states");
        PlayerLocation seekerLocation = locations.latest(matchId, seekerId).orElseThrow(() -> new MatchConflictException("Seeker location is unavailable"));
        PlayerLocation hiderLocation = locations.latest(matchId, hider.getUser().getId()).orElseThrow(() -> new MatchConflictException("Hider location is unavailable"));
        if (locations.distanceMeters(seekerLocation.latitude(), seekerLocation.longitude(), hiderLocation.latitude(), hiderLocation.longitude()) > rules.getCatchProximityMeters())
            throw new MatchConflictException("Players are not within catch proximity");
        token.use(now);
        hider.catchPlayer(now);
        if (participants.countByMatchIdAndRoleAndStatus(matchId, PlayerRole.HIDER, ParticipantStatus.ACTIVE) == 0)
            token.getMatch().finish(PlayerRole.SEEKER, now);
    }

    private String randomToken() {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
