package com.hidenseek.hide_n_seek_backend.auth.security;

import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;

import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class ApiAccessDeniedHandlerTest {

    @Test
    void handleAccessDeniedShouldReturn403() throws Exception {

        ApiAccessDeniedHandler handler =
                new ApiAccessDeniedHandler(JsonMapper.builder().build());

        MockHttpServletRequest request =
                new MockHttpServletRequest(
                        "GET",
                        "/api/v1/rooms/123/start"
                );

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        AccessDeniedException exception =
                new AccessDeniedException("Access denied");

        handler.handle(request, response, exception);

        assertEquals(
                HttpStatus.FORBIDDEN.value(),
                response.getStatus()
        );

        assertTrue(
                response.getContentType().startsWith("application/json")
        );

        String responseBody = response.getContentAsString();

        assertTrue(responseBody.contains("Forbidden"));
        assertTrue(responseBody.contains("403"));
        assertTrue(responseBody.contains("You do not have permission"));
        assertTrue(responseBody.contains("/api/v1/rooms/123/start"));
    }
}