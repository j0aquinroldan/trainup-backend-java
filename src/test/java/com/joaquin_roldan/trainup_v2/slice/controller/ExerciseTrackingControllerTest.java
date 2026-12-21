package com.joaquin_roldan.trainup_v2.slice.controller;

import com.joaquin_roldan.trainup_v2.config.SecurityConfig;
import com.joaquin_roldan.trainup_v2.controller.ExerciseTrackingController;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.service.ExerciseTrackingService;
import com.joaquin_roldan.trainup_v2.service.TokenService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.joaquin_roldan.trainup_v2.slice.controller.AuthHelper.getAuth;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExerciseTrackingController.class)
@Import(SecurityConfig.class)
public class ExerciseTrackingControllerTest {

    @MockitoBean
    ExerciseTrackingService exerciseTrackingService;
    @MockitoBean
    UserService userService;
    @MockitoBean
    TokenService tokenService;
    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(authorities = "USER")
    void  completeExercise_returns200_whenAuthenticated() throws Exception {
        mockMvc.perform(patch("/exercise-trackings/1/complete")
                        .with(authentication(getAuth())))
                .andExpect(status().isOk());
    }

    @Test
    void  completeExercise_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(patch("/exercise-trackings/1/complete"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/exercise-trackings/1/complete"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  completeExercise_returns404_whenNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Exercise tracking not found with id 1"))
                .when(exerciseTrackingService).complete(1L,1L);

        mockMvc.perform(patch("/exercise-trackings/1/complete")
                        .with(authentication(getAuth())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/exercise-trackings/1/complete"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  uncompleteExercise_returns200_WhenAuthenticated() throws Exception {
        mockMvc.perform(patch("/exercise-trackings/1/uncomplete")
                .with(authentication(getAuth())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  uncompleteExercise_returns404_whenNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Exercise tracking not found with id 1"))
                .when(exerciseTrackingService).uncomplete(1L,1L);

        mockMvc.perform(patch("/exercise-trackings/1/uncomplete")
                .with(authentication(getAuth())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/exercise-trackings/1/uncomplete"));
    }


    @Test
    @WithMockUser(authorities = "USER")
    void  uncompleteExercise_returns405_whenNotSupportedHttpMethodIsSent() throws Exception {

        mockMvc.perform(delete("/exercise-trackings/1/uncomplete"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value("Request method 'DELETE' is not supported"))
                .andExpect(jsonPath("$.path").value("/exercise-trackings/1/uncomplete"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  uncompleteExercise_returns400_whenTypeMismatchOnParam() throws Exception {

        mockMvc.perform(patch("/exercise-trackings/aaaa/uncomplete"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Error on param 'id'. Type mismatch"))
                .andExpect(jsonPath("$.path").value("/exercise-trackings/aaaa/uncomplete"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  uncompleteExercise_returns500_whenUnknownError() throws Exception {
        doThrow(new RuntimeException("error"))
                .when(exerciseTrackingService).uncomplete(1L,1L);

        mockMvc.perform(patch("/exercise-trackings/1/uncomplete"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.path").value("/exercise-trackings/1/uncomplete"));
    }
}