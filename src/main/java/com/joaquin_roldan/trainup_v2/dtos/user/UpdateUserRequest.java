package com.joaquin_roldan.trainup_v2.dtos.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(min = 2, max = 100) String displayName,
        @Email String email
) {
}
