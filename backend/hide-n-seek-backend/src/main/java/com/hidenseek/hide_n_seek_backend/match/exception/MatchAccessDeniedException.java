package com.hidenseek.hide_n_seek_backend.match.exception;

public class MatchAccessDeniedException extends RuntimeException {
    public MatchAccessDeniedException(String message) {
        super(message);
    }
}
