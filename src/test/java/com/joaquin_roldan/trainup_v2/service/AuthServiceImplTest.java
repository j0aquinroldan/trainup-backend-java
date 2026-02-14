package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateFieldException;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import com.joaquin_roldan.trainup_v2.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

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

    @InjectMocks
    private AuthServiceImpl authService;

    private static CreateUserDto defaultUserRequest() {
        return CreateUserDto.builder()
                .displayName("user")
                .email("user@mail.com")
                .password("123")
                .build();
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

        DuplicateFieldException ex = assertThrows( DuplicateFieldException.class,
                ()-> authService.register(defaultUserRequest())
        );

        verify(userService, times(1)).createUser(any());
        verifyNoMoreInteractions(userService);
        verifyNoInteractions(tokenService);
    }


    // Tests de login
    @Test
    void shouldLoginSuccessfullyWithValidCredentials() {  }

    @Test
    void shouldThrowExceptionWhenPasswordIsIncorrect() {
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
    }

    @Test
    void shouldGenerateTokenAfterSuccessfulLogin() {

    }
}