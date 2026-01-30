package com.joaquin_roldan.trainup_v2.exceptions;

import java.time.LocalDateTime;

public record ErrorDTO(
        String error,
        int status,
        String message,
        LocalDateTime timestamp
) {
}
