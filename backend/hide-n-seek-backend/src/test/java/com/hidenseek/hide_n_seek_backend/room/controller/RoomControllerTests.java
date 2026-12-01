package com.hidenseek.hide_n_seek_backend.room.controller;

import com.hidenseek.hide_n_seek_backend.auth.security.*;
import com.hidenseek.hide_n_seek_backend.auth.service.JwtService;
import com.hidenseek.hide_n_seek_backend.common.exception.GlobalExceptionHandler;
import com.hidenseek.hide_n_seek_backend.room.dto.RoomResponse;
import com.hidenseek.hide_n_seek_backend.room.entity.RoomStatus;
import com.hidenseek.hide_n_seek_backend.room.service.RoomService;
import com.hidenseek.hide_n_seek_backend.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
@Import({SecurityConfig.class, ApiAccessDeniedHandler.class, ApiAuthenticationEntryPoint.class, JwtConfiguration.class, JwtService.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {"app.jwt.secret=test-secret-for-room-controller-tests-32-bytes-minimum", "app.jwt.expiration=PT15M"})
class RoomControllerTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private JwtService jwtService;
    @MockitoBean private RoomService roomService;

    @Test
    void createsRoomForAuthenticatedUser() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID roomId = UUID.randomUUID();
        when(roomService.createRoom(eq(userId), eq(6))).thenReturn(room(roomId, userId));

        mockMvc.perform(post("/api/v1/rooms").header("Authorization", bearer(userId)).contentType(MediaType.APPLICATION_JSON).content("{\"maxPlayers\":6}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/rooms/" + roomId))
                .andExpect(jsonPath("$.inviteCode").value("ABC123"))
                .andExpect(jsonPath("$.maxPlayers").value(6));
    }

    @Test
    void rejectsInvalidRoomCapacity() throws Exception {
        mockMvc.perform(post("/api/v1/rooms").header("Authorization", bearer(UUID.randomUUID())).contentType(MediaType.APPLICATION_JSON).content("{\"maxPlayers\":3}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(roomService);
    }

    @Test
    void requiresAuthenticationForRooms() throws Exception {
        mockMvc.perform(get("/api/v1/rooms/" + UUID.randomUUID())).andExpect(status().isUnauthorized());
    }

    @Test
    void joinsRoomWithAuthenticatedUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(roomService.joinRoom(eq(userId), eq("abc123"))).thenReturn(room(UUID.randomUUID(), userId));
        mockMvc.perform(post("/api/v1/rooms/join").header("Authorization", bearer(userId)).contentType(MediaType.APPLICATION_JSON).content("{\"inviteCode\":\"abc123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    private String bearer(UUID userId) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn("player@example.com");
        when(user.getUsername()).thenReturn("player");
        return "Bearer " + jwtService.generateToken(user);
    }

    private RoomResponse room(UUID roomId, UUID userId) {
        return new RoomResponse(roomId, "ABC123", userId, RoomStatus.WAITING, 6, Instant.parse("2026-01-01T00:00:00Z"), List.of());
    }
}
