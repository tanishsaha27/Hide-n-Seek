package com.hidenseek.hide_n_seek_backend.common.exception;

import com.hidenseek.hide_n_seek_backend.common.response.ErrorResponse;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    @Test
    void handleUserNotFoundShouldReturn404() {

        GlobalExceptionHandler handler =
                new GlobalExceptionHandler();

        MockHttpServletRequest request =
                new MockHttpServletRequest(
                        "GET",
                        "/api/v1/users/me"
                );

        UserNotFoundException exception =
                new UserNotFoundException("User not found");

        ResponseEntity<ErrorResponse> response =
                handler.handleUserNotFound(exception, request);

        assertEquals(
                HttpStatus.NOT_FOUND,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(404, response.getBody().status());

        assertEquals(
                "User not found",
                response.getBody().message()
        );

        assertEquals(
                "/api/v1/users/me",
                response.getBody().path()
        );
    }
}