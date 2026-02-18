package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;

public interface TokenService {

    String generateToken(UserDTO user);

    void validateToken(String token);

    String extractEmail(String token);
}
