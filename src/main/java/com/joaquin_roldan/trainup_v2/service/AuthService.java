package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;

public interface AuthService {
    String login(LoginRequestDTO loginRequestDTO);
    String createUser(CreateUserDto createUserDto);
}
