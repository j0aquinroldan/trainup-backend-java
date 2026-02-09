package com.joaquin_roldan.trainup_v2.exceptions;

import java.time.Instant;

public record ErrorDTO(
        String error,
        int status,
        String message,
        Instant timestamp,
        String path
) {
}
