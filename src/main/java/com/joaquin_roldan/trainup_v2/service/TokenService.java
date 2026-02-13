package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import org.springframework.security.core.userdetails.UserDetails;

public interface TokenService {

    String generateToken(UserDTO user);

    boolean validateToken(String token);

    String extractEmail(String token);

    boolean isTokenValid(String token, UserDetails userDetails);
}
