package com.joaquin_roldan.trainup_v2.dtos.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record CreateUserDto(
        @NotBlank(message = "email is required")
        @Email
        String email,
        @NotBlank(message = "displayName is required")
        String displayName,
        @NotBlank(message = "password is required")
        String password
) {
}
