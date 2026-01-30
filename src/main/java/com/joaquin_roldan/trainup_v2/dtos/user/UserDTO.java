package com.joaquin_roldan.trainup_v2.dtos.user;

import com.joaquin_roldan.trainup_v2.model.User;

import java.time.LocalDateTime;

public record UserDTO(
        Long id,
        String username,
        String email,
        LocalDateTime createdAt
) {

    public static UserDTO from(User user){
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
