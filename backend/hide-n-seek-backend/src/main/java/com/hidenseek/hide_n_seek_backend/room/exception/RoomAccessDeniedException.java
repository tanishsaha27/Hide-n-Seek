package com.hidenseek.hide_n_seek_backend.room.exception;

public class RoomAccessDeniedException extends RuntimeException {
    public RoomAccessDeniedException(String message) {
        super(message);
    }
}
