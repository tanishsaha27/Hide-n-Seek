package com.hidenseek.hide_n_seek_backend.room.service;

import com.hidenseek.hide_n_seek_backend.room.repository.GameRoomRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class InviteCodeGenerator {
    private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final int CODE_LENGTH = 6;
    private final SecureRandom random = new SecureRandom();
    private final GameRoomRepository roomRepository;

    public InviteCodeGenerator(GameRoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public String nextAvailableCode() {
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder code = new StringBuilder(CODE_LENGTH);
            for (int index = 0; index < CODE_LENGTH; index++) code.append(ALPHABET[random.nextInt(ALPHABET.length)]);
            if (!roomRepository.existsByInviteCode(code.toString())) return code.toString();
        }
        throw new IllegalStateException("Could not generate a unique room invite code");
    }
}
