package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateFieldException;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import com.joaquin_roldan.trainup_v2.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private TokenService tokenService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private static CreateUserDto defaultUserRequest() {
        return CreateUserDto.builder()
                .displayName("user")
                .email("user@mail.com")
                .password("123")
                .build();
    }

    private static LoginRequestDTO defaultLoginRequest() {
        return new LoginRequestDTO("user@mail.com", "123");
    }

    private static User defaultUser() {
        return User.builder()
                .id(1L)
                .displayName("user")
                .email("user@mail.com")
                .password("123")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .followedRoutines(Set.of())
                .build();
    }

    private static UserDTO defaultUserDTO() {
        return new UserDTO(1L,
                "user",
                "user@mail.com",
                Role.USER,
                List.of());
    }

    // Tests de register
    @Test
    void register_shouldRegisterNewUser() {
        CreateUserDto req =defaultUserRequest();
        UserDTO userDTO = new UserDTO(
                1L,
                "user",
                "user@mail.com",
                Role.USER,
                List.of());

        when(userService.createUser(defaultUserRequest())).thenReturn(userDTO);
        when(tokenService.generateToken(userDTO)).thenReturn("token");

        String result = authService.register(req);

        assertEquals("token",result);
        verify(userService,times(1)).createUser(req);
        verify(tokenService,times(1)).generateToken(userDTO);
    }

    @Test
    void register_shouldThrowExceptionWhenEmailAlreadyExists() {
        when(userService.createUser(any())).thenThrow(DuplicateFieldException.class);

        assertThrows( DuplicateFieldException.class,
                ()-> authService.register(defaultUserRequest())
        );
        verify(userService, times(1)).createUser(any());
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(tokenService);
    }


    // Tests de login
    @Test
    void login_shouldLoginSuccessfully_WithValidCredentials() {
        User user = defaultUser();
        Authentication authMock = mock(Authentication.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authMock);
        when(authMock.getPrincipal()).thenReturn(user);
        when(tokenService.generateToken(any())).thenReturn("token");

        String token = authService.login(defaultLoginRequest());

        assertEquals("token", token);
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verifyNoMoreInteractions(authenticationManager);
        verify(authMock, times(1)).getPrincipal();
        verifyNoMoreInteractions(authMock);
        verify(tokenService, times(1)).generateToken(any());
        verifyNoMoreInteractions(tokenService);
    }

    @Test
    void login_shouldThrowExceptionWhenPasswordIsIncorrect() {
        when(authenticationManager.authenticate(any())).thenThrow(mock(AuthenticationException.class));

        assertThrows(AuthenticationException.class,
                ()-> authService.login(defaultLoginRequest()));

        verify(authenticationManager,times(1)).authenticate(any());
        verifyNoMoreInteractions(authenticationManager);
        verifyNoInteractions(tokenService);
    }

}