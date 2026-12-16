package com.joaquin_roldan.trainup_v2.slice.controller;

import com.joaquin_roldan.trainup_v2.config.SecurityConfig;
import com.joaquin_roldan.trainup_v2.controller.RoutineTrackingController;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import com.joaquin_roldan.trainup_v2.service.TokenService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoutineTrackingController.class)
@Import(SecurityConfig.class)
public class RoutineTrackingControllerTest {

    @MockitoBean
    RoutineTrackingService routineTrackingService;
    @MockitoBean
    UserService userService;
    @MockitoBean
    TokenService tokenService;
    @Autowired
    private MockMvc mockMvc;

    private Authentication getAuth() {
        User user = User.builder().id(1L).build();
        return new UsernamePasswordAuthenticationToken(
                user,
                null,
                List.of()
        );
    }

    @Test
    void  followRoutine_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/users/routines/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = "USER")
    void followRoutine_returns200_() throws Exception {
        RoutineTrackingDTO dto = new RoutineTrackingDTO(1L, mock(RoutineDTO.class), LocalDateTime.now(), null, WorkoutStatus.PENDING);
        when(routineTrackingService.create(1L,1L)).thenReturn(dto);

        mockMvc.perform(post("/users/routines/1")
                .with(authentication(getAuth())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void followRoutine_returns404_whenUserNotFound() throws Exception {
        when(routineTrackingService.create(1L,1L)).thenThrow(new ResourceNotFoundException("User not found with id: 1" ));

        mockMvc.perform(post("/users/routines/1")
                        .with(authentication(getAuth())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  unFollowRoutine_returns204_() throws Exception {
        doNothing().when(routineTrackingService).remove(1L,1L);

        mockMvc.perform(delete("/users/routines/1")
                .with(authentication(getAuth())))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  unFollowRoutine_returns404_() throws Exception {
        doThrow( new ResourceNotFoundException("Routine with id '1' not found or is not followed by user 1"))
                .when(routineTrackingService).remove(1L,1L);

        mockMvc.perform(delete("/users/routines/1")
                .with(authentication(getAuth())))
                .andExpect(status().isNotFound());
    }
    @Test
    @WithMockUser(authorities = "USER")
    void  unFollowRoutine_returns400_whenTypeMismatchOnParam() throws Exception {
        mockMvc.perform(delete("/users/routines/f")
                .with(authentication(getAuth())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Error on param 'trackingId'. Type mismatch"))
                .andExpect(jsonPath("$.path").value("/users/routines/f"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getRoutineTrackings_returns200_whenUserExistsAndStatusesIsNull() throws Exception {
        when(routineTrackingService.getRoutinesByUser(1L,null)).thenReturn(List.of());

        mockMvc.perform(get("/users/routines")
                .with(authentication(getAuth())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getRoutineTrackings_returns405_whenNotSupportedHttpMethodIsSent() throws Exception {
        when(routineTrackingService.getRoutinesByUser(1L,null)).thenReturn(List.of());

        mockMvc.perform(delete("/users/routines")
                .with(authentication(getAuth())))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value("Request method 'DELETE' is not supported"))
                .andExpect(jsonPath("$.path").value("/users/routines"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getRoutineTrackings_returns500_whenUnknownError() throws Exception {
        when(routineTrackingService.getRoutinesByUser(1L,null)).thenThrow(new RuntimeException("error"));

        mockMvc.perform(get("/users/routines"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.path").value("/users/routines"));
    }
}