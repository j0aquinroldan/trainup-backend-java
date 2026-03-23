package com.joaquin_roldan.trainup_v2.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joaquin_roldan.trainup_v2.controller.UserController;
import com.joaquin_roldan.trainup_v2.dtos.user.UpdateUserRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.UserProfileDTO;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.service.TokenService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @MockitoBean
    UserService userService;
    @MockitoBean
    TokenService tokenService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "USER")
    void  getUser() throws Exception {
        UserDTO userDTO = new UserDTO(1L,"test","test@test.com", Role.USER, List.of());
        when(userService.getByID(1L)).thenReturn(userDTO);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(userDTO.email()));
    }

    @Test
    @WithMockUser(roles = "USER")
    void  getUser_returns404_whenUserNotFound() throws Exception {
        when(userService.getByID(1L)).thenThrow(new ResourceNotFoundException("User not found with id: 1"));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found with id: 1"))
                .andExpect(jsonPath("$.path").value("/users/1"));
    }

    @Test
    void  getUser_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/users/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void update_returns401_whenNotAuthenticated( ) throws Exception {
        mockMvc.perform(patch("/users/me")
                        .with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void update_returns200_whenUserIsLogged( ) throws Exception {
        User user = User.builder().id(1L).displayName("test").email("test@test.com").build();
        UpdateUserRequest request = new UpdateUserRequest("edited", "edited@test.com");
        UserDTO userDTO = new UserDTO(1L, "edited", "edited@test.com",Role.USER, List.of());

        when(userService.updateUser(1L, request)).thenReturn(userDTO);

        mockMvc.perform(patch("/users/me")
                        .with(user(user))
                        .with(csrf())
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value(request.displayName()))
                .andExpect(jsonPath("$.email").value(request.email()));
    }

    @Test
    void update_returns400_whenEmailNotValid( ) throws Exception {
        User user = User.builder().id(1L).displayName("test").email("test@test.com").build();
        UpdateUserRequest request = new UpdateUserRequest(null, "Invalid");

        mockMvc.perform(patch("/users/me")
                        .with(user(user))
                        .with(csrf())
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("email: must be a well-formed email address"))
                .andExpect(jsonPath("$.path").value("/users/me"));;
    }

    @Test
    void update_returns400_whenNameTooShort( ) throws Exception {
        User user = User.builder().id(1L).displayName("test").email("test@test.com").build();
        UpdateUserRequest request = new UpdateUserRequest("a", null);

        mockMvc.perform(patch("/users/me")
                        .with(user(user))
                        .with(csrf())
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("displayName: size must be between 2 and 100"))
                .andExpect(jsonPath("$.path").value("/users/me"));;
    }

    @Test
    void  getCurrentUser_returns200_whenIsUserLogged() throws Exception {
        User user = User.builder().id(1L).displayName("test").email("test@test.com").build();
        UserProfileDTO userProfileDTO = new UserProfileDTO(1L, "test", "test@test.com",Role.USER, List.of());

        when(userService.currentUser(any(User.class))).thenReturn(userProfileDTO);

        mockMvc.perform(get("/users/me")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.displayName").value("test"))
                .andExpect(jsonPath("$.email").value("test@test.com"));
    }

    @Test
    void  getCurrentUser_returns404_whenUserNotFound() throws Exception {
        User user = User.builder().id(1L).displayName("test").email("test@test.com").build();

        when(userService.currentUser(any(User.class))).thenThrow(new ResourceNotFoundException("User not found with id: 1"));

        mockMvc.perform(get("/users/me")
                        .with(user(user)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found with id: 1"))
                .andExpect(jsonPath("$.path").value("/users/me"));
    }

    @Test
    void  getCurrentUser_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(authorities = "USER")
    void  getUser_returns405_whenNotSupportedHttpMethodIsSent() throws Exception {

        mockMvc.perform(delete("/users/1")
                        .with(csrf()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value("Request method 'DELETE' is not supported"))
                .andExpect(jsonPath("$.path").value("/users/1"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getUser_returns400_whenTypeMismatchOnParam() throws Exception {

        mockMvc.perform(get("/users/f"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Error on param 'id'. Type mismatch"))
                .andExpect(jsonPath("$.path").value("/users/f"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getUser_returns500_whenUnknownError() throws Exception {
        when(userService.getByID(1L)).thenThrow(new RuntimeException("error"));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.path").value("/users/1"));
    }
}
