package com.hidenseek.hide_n_seek_backend.location;

import jakarta.validation.constraints.*;

import java.time.Instant;

public record LocationUpdateRequest(@DecimalMin("-90.0") @DecimalMax("90.0") double latitude,
                                    @DecimalMin("-180.0") @DecimalMax("180.0") double longitude,
                                    @DecimalMin("0.0") double accuracyMeters, @NotNull Instant capturedAt,
                                    @Min(0) long sequence) {
}
