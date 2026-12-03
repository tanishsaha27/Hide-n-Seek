package com.hidenseek.hide_n_seek_backend.match.service;

import com.hidenseek.hide_n_seek_backend.config.GameProperties;
import com.hidenseek.hide_n_seek_backend.match.dto.MatchSnapshotResponse;
import com.hidenseek.hide_n_seek_backend.match.entity.*;
import com.hidenseek.hide_n_seek_backend.match.exception.*;
import com.hidenseek.hide_n_seek_backend.match.repository.*;
import com.hidenseek.hide_n_seek_backend.room.entity.*;
import com.hidenseek.hide_n_seek_backend.room.exception.RoomNotFoundException;
import com.hidenseek.hide_n_seek_backend.room.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.*;
import java.util.*;

@Service
public class MatchService {
    private final GameRoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final GameMatchRepository matchRepository;
    private final MatchParticipantRepository participantRepository;
    private final GameProperties rules;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public MatchService(GameRoomRepository rooms, RoomMemberRepository members, GameMatchRepository matches, MatchParticipantRepository participants, GameProperties rules, Clock clock) {
        this.roomRepository = rooms;
        this.roomMemberRepository = members;
        this.matchRepository = matches;
        this.participantRepository = participants;
        this.rules = rules;
        this.clock = clock;
    }

    @Transactional
    public MatchSnapshotResponse start(UUID hostId, UUID roomId) {
        GameRoom room = roomRepository.findByIdForUpdate(roomId).orElseThrow(() -> new RoomNotFoundException("Room not found"));
        if (!room.getHost().getId().equals(hostId))
            throw new MatchAccessDeniedException("Only the room host can start a match");
        if (room.getStatus() != RoomStatus.WAITING)
            throw new MatchConflictException("This room has already started or closed");
        List<RoomMember> members = roomMemberRepository.findAllByRoomIdOrderByJoinedAtAsc(roomId);
        if (members.size() < 4 || members.size() > room.getMaxPlayers())
            throw new MatchConflictException("A match requires 4 to " + room.getMaxPlayers() + " players");
        if (members.stream().anyMatch(member -> !member.isReady()))
            throw new MatchConflictException("Every room member must be ready before starting");
        Instant now = clock.instant();
        GameMatch match = matchRepository.save(new GameMatch(room, now, now.plus(rules.getHidingDuration()), rules.getInitialZoneRadiusMeters()));
        int seekerIndex = random.nextInt(members.size());
        for (int index = 0; index < members.size(); index++)
            participantRepository.save(new MatchParticipant(match, members.get(index).getUser(), index == seekerIndex ? PlayerRole.SEEKER : PlayerRole.HIDER, now));
        room.start();
        return snapshot(match, participantRepository.findByMatchIdAndUserId(match.getId(), hostId).orElseThrow());
    }

    @Transactional(readOnly = true)
    public MatchSnapshotResponse snapshot(UUID userId, UUID matchId) {
        GameMatch match = matchRepository.findById(matchId).orElseThrow(() -> new MatchNotFoundException("Match not found"));
        return snapshot(match, participantRepository.findByMatchIdAndUserId(matchId, userId).orElseThrow(() -> new MatchAccessDeniedException("You are not a participant in this match")));
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void advanceExpiredPhases() {
        Instant now = clock.instant();
        for (GameMatch match : matchRepository.findAllByStatusInAndPhaseEndsAtLessThanEqual(List.of(MatchStatus.HIDING, MatchStatus.HUNTING, MatchStatus.FINAL_COUNTDOWN), now))
            advance(match, now);
    }

    void advance(GameMatch match, Instant now) {
        if (match.getStatus() == MatchStatus.HIDING) {
            match.beginPhase(MatchStatus.HUNTING, now, now.plus(rules.getZoneShrinkInterval()));
            return;
        }
        if (match.getStatus() == MatchStatus.HUNTING) {
            match.shrinkZone(rules.getFinalZoneRadiusMeters(), rules.getZoneShrinkFraction());
            if (match.getZoneRadiusMeters() <= rules.getFinalZoneRadiusMeters())
                match.beginPhase(MatchStatus.FINAL_COUNTDOWN, now, now.plus(rules.getFinalCountdownDuration()));
            else match.beginPhase(MatchStatus.HUNTING, now, now.plus(rules.getZoneShrinkInterval()));
            return;
        }
        if (match.getStatus() == MatchStatus.FINAL_COUNTDOWN) match.finish(PlayerRole.HIDER, now);
    }

    private MatchSnapshotResponse snapshot(GameMatch match, MatchParticipant requester) {
        return new MatchSnapshotResponse(match.getId(), match.getRoom().getId(), match.getStatus(), requester.getRole(), requester.getStatus(), match.getPhaseEndsAt(), match.getZoneRadiusMeters(), (int) participantRepository.countByMatchIdAndStatus(match.getId(), ParticipantStatus.ACTIVE), match.getWinnerRole());
    }
}
