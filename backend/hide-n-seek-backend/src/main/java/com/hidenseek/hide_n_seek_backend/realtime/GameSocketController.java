package com.hidenseek.hide_n_seek_backend.realtime;

import com.hidenseek.hide_n_seek_backend.location.*;
import com.hidenseek.hide_n_seek_backend.match.repository.MatchParticipantRepository;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.*;

@Controller
public class GameSocketController {
    private final LocationService locations;
    private final MatchParticipantRepository participants;
    private final SimpMessagingTemplate broker;

    public GameSocketController(LocationService locations, MatchParticipantRepository participants, SimpMessagingTemplate broker) {
        this.locations = locations;
        this.participants = participants;
        this.broker = broker;
    }

    @MessageMapping("/matches/{matchId}/location")
    public void location(@DestinationVariable UUID matchId, @Payload LocationUpdateRequest request, Principal principal) {
        UUID sender = UUID.fromString(principal.getName());
        locations.submit(sender, matchId, request);
        participants.findAllByMatchId(matchId).forEach(participant -> {
            UUID recipient = participant.getUser().getId();
            broker.convertAndSendToUser(recipient.toString(), "/queue/matches/" + matchId + "/locations", locations.visibleTo(recipient, matchId));
        });
    }
}
