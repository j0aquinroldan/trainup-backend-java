package com.joaquin_roldan.trainup_v2.slice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joaquin_roldan.trainup_v2.config.SecurityConfig;
import com.joaquin_roldan.trainup_v2.controller.AuthController;
import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;
import com.joaquin_roldan.trainup_v2.service.AuthService;
import com.joaquin_roldan.trainup_v2.service.TokenService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
public class AuthControllerSliceTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private AuthService authService;
    @MockitoBean
    UserService userService;
    @MockitoBean
    TokenService tokenService;

    @Test
    void login_setsCookieExpirationToJwtExpiration() throws Exception {
        LoginRequestDTO request = new LoginRequestDTO("test@mail.com", "pass");
        when(authService.login(request)).thenReturn("token");

        mockMvc.perform(post("/auth/login")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=900")));
    }


    @Test
    void register_returns400_whenEmailNotPresent() throws Exception {

        CreateUserDto request = new CreateUserDto(null, "test", "pass");

        mockMvc.perform(post("/auth/register")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/auth/register"));
    }

    @Test
    void login_returns400_whenPasswordNotPresent() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO("test@mail.com", null);

        mockMvc.perform(post("/auth/login")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/auth/login"));
    }

    @Test
    void login_returns401_whenCredentialsAreInvalid() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO("test@mail.com", "wrong");

        when(authService.login(request)).thenThrow(new BadCredentialsException(""));

        mockMvc.perform(post("/auth/login")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/auth/login"));
    }
}
