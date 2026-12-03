package com.hidenseek.hide_n_seek_backend.location;

import com.hidenseek.hide_n_seek_backend.config.LocationProperties;
import com.hidenseek.hide_n_seek_backend.match.entity.*;
import com.hidenseek.hide_n_seek_backend.match.exception.MatchAccessDeniedException;
import com.hidenseek.hide_n_seek_backend.match.exception.MatchConflictException;
import com.hidenseek.hide_n_seek_backend.match.repository.MatchParticipantRepository;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LocationService {
    private final MatchParticipantRepository participants;
    private final LocationProperties rules;
    private final Clock clock;
    private final Map<UUID, Map<UUID, PlayerLocation>> latest = new ConcurrentHashMap<>();

    public LocationService(MatchParticipantRepository participants, LocationProperties rules, Clock clock) {
        this.participants = participants;
        this.rules = rules;
        this.clock = clock;
    }

    public PlayerLocation submit(UUID userId, UUID matchId, LocationUpdateRequest request) {

        MatchParticipant participant = participants.findByMatchIdAndUserId(matchId, userId).orElseThrow(()
                -> new MatchAccessDeniedException("You are not a participant in this match"));

        if (participant.getStatus() != ParticipantStatus.ACTIVE)
            throw new MatchConflictException("Only active players may share location");

        Instant now = clock.instant();

        if (request.capturedAt().isBefore(now.minus(rules.getMaxAge())) ||
                request.capturedAt().isAfter(now.plusSeconds(5)))
            throw new MatchConflictException("Location update is stale or from the future");

        if (request.accuracyMeters() > rules.getMaxAccuracyMeters())
            throw new MatchConflictException("Location accuracy is insufficient");

        Map<UUID, PlayerLocation> positions = latest.computeIfAbsent(matchId, unused -> new ConcurrentHashMap<>());
        PlayerLocation previous = positions.get(userId);

        if (previous != null) {
            if (request.sequence() <= previous.sequence())
                throw new MatchConflictException("Location sequence is out of order");
            double seconds = Duration.between(previous.capturedAt(), request.capturedAt()).toMillis() / 1000d;
            if (seconds > 0 && distanceMeters(previous.latitude(), previous.longitude(), request.latitude(), request.longitude()) / seconds > rules.getMaxSpeedMetersPerSecond())
                throw new MatchConflictException("Location movement is implausible");
        }
        PlayerLocation current = new PlayerLocation(matchId, userId, request.latitude(), request.longitude(), request.accuracyMeters(), request.capturedAt(), request.sequence());
        positions.put(userId, current);
        return current;
    }

    public Optional<PlayerLocation> latest(UUID matchId, UUID userId) {
        return Optional.ofNullable(latest.getOrDefault(matchId, Map.of()).get(userId));
    }

    public Map<UUID, PlayerLocation> visibleTo(UUID requesterId, UUID matchId) {
        MatchParticipant requester = participants.findByMatchIdAndUserId(matchId, requesterId).orElseThrow(()
                -> new MatchAccessDeniedException("You are not a participant in this match"));
        Map<UUID, PlayerLocation> positions = latest.getOrDefault(matchId, Map.of());
        if (requester.getRole() == PlayerRole.SEEKER)
            return positions.containsKey(requesterId) ? Map.of(requesterId, positions.get(requesterId)) : Map.of();
        Set<UUID> active = participants.findAllByMatchId(matchId).stream().filter(item -> item.getStatus() == ParticipantStatus.ACTIVE).map(item -> item.getUser().getId()).collect(java.util.stream.Collectors.toSet());
        Map<UUID, PlayerLocation> allowed = new HashMap<>();
        active.forEach(id -> {
            if (positions.containsKey(id)) allowed.put(id, positions.get(id));
        });
        return Map.copyOf(allowed);
    }

    public double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371000d;
        double dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
