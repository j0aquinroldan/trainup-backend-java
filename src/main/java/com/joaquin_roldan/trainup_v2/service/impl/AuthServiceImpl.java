package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.UserMapper;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.service.AuthService;
import com.joaquin_roldan.trainup_v2.service.TokenService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final TokenService tokenService;
    private final UserService userService;
    private final AuthenticationManager authManager;

    @Override
    public String login(LoginRequestDTO loginRequestDTO) {
            final Authentication authRequest = new UsernamePasswordAuthenticationToken(loginRequestDTO.email(), loginRequestDTO.password());
            Authentication auth = authManager.authenticate(authRequest);
            User user = (User) auth.getPrincipal();
            return tokenService.generateToken(UserMapper.toDTO(user));
    }

    @Override
    public String register(CreateUserDto createUserDto) {
        UserDTO user = userService.createUser(createUserDto);
        return tokenService.generateToken(user);
    }
}
