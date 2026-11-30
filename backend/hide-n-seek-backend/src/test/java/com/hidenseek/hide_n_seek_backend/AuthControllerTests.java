package com.hidenseek.hide_n_seek_backend;

import com.jayway.jsonpath.JsonPath;
import com.hidenseek.hide_n_seek_backend.auth.controller.AuthController;
import com.hidenseek.hide_n_seek_backend.auth.security.ApiAccessDeniedHandler;
import com.hidenseek.hide_n_seek_backend.auth.security.ApiAuthenticationEntryPoint;
import com.hidenseek.hide_n_seek_backend.auth.security.JwtConfiguration;
import com.hidenseek.hide_n_seek_backend.auth.security.SecurityConfig;
import com.hidenseek.hide_n_seek_backend.auth.service.JwtService;
import com.hidenseek.hide_n_seek_backend.common.exception.GlobalExceptionHandler;
import com.hidenseek.hide_n_seek_backend.common.exception.InvalidCredentialsException;
import com.hidenseek.hide_n_seek_backend.common.exception.UserAlreadyExistsException;
import com.hidenseek.hide_n_seek_backend.user.entity.User;
import com.hidenseek.hide_n_seek_backend.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
@Import({
        SecurityConfig.class,
        ApiAccessDeniedHandler.class,
        ApiAuthenticationEntryPoint.class,
        JwtConfiguration.class,
        JwtService.class,
        GlobalExceptionHandler.class,
        AuthControllerTests.ProtectedEndpoint.class
})
@TestPropertySource(properties = {
        "app.jwt.secret=test-secret-for-auth-controller-tests-32-bytes-minimum",
        "app.jwt.expiration=PT15M"
})
class AuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private UserService userService;

    @Test
    void registrationSucceedsWithoutAuthentication() throws Exception {
        User user = user(UUID.randomUUID(), "player-one", "player@example.com");
        when(userService.registerUser("player-one", "player@example.com", "password123"))
                .thenReturn(user);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "player-one",
                                  "email": "player@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("player-one"))
                .andExpect(jsonPath("$.email").value("player@example.com"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void duplicateEmailReturnsConflict() throws Exception {
        when(userService.registerUser(anyString(), anyString(), anyString()))
                .thenThrow(new UserAlreadyExistsException("Email already registered"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "player-one",
                                  "email": "player@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void duplicateUsernameReturnsConflict() throws Exception {
        when(userService.registerUser(anyString(), anyString(), anyString()))
                .thenThrow(new UserAlreadyExistsException("Username already taken"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "player-one",
                                  "email": "player@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidRegistrationInputReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "",
                                  "email": "not-an-email",
                                  "password": "short"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").isMap());

        verifyNoInteractions(userService);
    }

    @Test
    void loginReturnsSignedJwtAndBasicUserData() throws Exception {
        UUID userId = UUID.randomUUID();
        User user = user(userId, "player-one", "player@example.com");
        when(userService.authenticateUser("player@example.com", "password123"))
                .thenReturn(user);

        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "player@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.user.username").value("player-one"))
                .andExpect(jsonPath("$.user.email").value("player@example.com"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = JsonPath.read(response, "$.accessToken");
        assertEquals(userId.toString(), jwtDecoder.decode(token).getSubject());
    }

    @Test
    void incorrectPasswordReturnsUnauthorized() throws Exception {
        when(userService.authenticateUser("player@example.com", "incorrect"))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "player@example.com",
                                  "password": "incorrect"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRejectsMissingAndInvalidJwt() throws Exception {
        mockMvc.perform(get("/api/v1/test/protected"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/test/protected")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validJwtAuthenticatesProtectedEndpoint() throws Exception {
        String token = jwtService.generateToken(
                user(UUID.randomUUID(), "player-one", "player@example.com")
        );

        mockMvc.perform(get("/api/v1/test/protected")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("authenticated"));
    }

    private static User user(UUID id, String username, String email) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        when(user.getUsername()).thenReturn(username);
        when(user.getEmail()).thenReturn(email);
        when(user.getCreatedAt()).thenReturn(Instant.parse("2026-01-01T00:00:00Z"));
        return user;
    }

    @RestController
    static class ProtectedEndpoint {

        @GetMapping("/api/v1/test/protected")
        String protectedEndpoint() {
            return "authenticated";
        }
    }
}

