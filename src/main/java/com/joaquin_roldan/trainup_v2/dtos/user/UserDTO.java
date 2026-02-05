package com.joaquin_roldan.trainup_v2.dtos.user;

import com.joaquin_roldan.trainup_v2.model.Role;

public record UserDTO(
        Long id,
        String username,
        String email,
        Role role
) {}
