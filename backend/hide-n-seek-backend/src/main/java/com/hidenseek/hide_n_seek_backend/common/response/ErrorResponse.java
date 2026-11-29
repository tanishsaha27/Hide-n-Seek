package com.hidenseek.hide_n_seek_backend.common.response;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(

        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors

) {}