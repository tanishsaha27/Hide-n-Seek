package com.hidenseek.hide_n_seek_backend.catching;

import jakarta.validation.constraints.NotBlank;

public record VerifyCatchRequest(@NotBlank String token) {
}
