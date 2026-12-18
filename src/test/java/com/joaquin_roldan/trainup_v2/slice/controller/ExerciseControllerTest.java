package com.joaquin_roldan.trainup_v2.slice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joaquin_roldan.trainup_v2.config.SecurityConfig;
import com.joaquin_roldan.trainup_v2.controller.ExerciseController;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseRequest;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceInUseException;
import com.joaquin_roldan.trainup_v2.service.ExerciseService;
import com.joaquin_roldan.trainup_v2.service.TokenService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExerciseController.class)
@Import(SecurityConfig.class)
public class ExerciseControllerTest {

    @MockitoBean
    ExerciseService exerciseService;
    @MockitoBean
    UserService userService;
    @MockitoBean
    TokenService tokenService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(authorities = "USER")
    void  create_returns403_whenRoleIsUser() throws Exception {
        ExerciseRequest request = new ExerciseRequest("test", "test", "test");
        mockMvc.perform(post("/exercises")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void  create_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/exercises"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void  create_returns201_whenRoleIsAdminAndRequestIsValid() throws Exception {
        ExerciseDTO exerciseDTO = new ExerciseDTO(1L,"test", "test", "test");
        ExerciseRequest request = new ExerciseRequest("test", "test", "test");

        when(exerciseService.create(request)).thenReturn(exerciseDTO);

        mockMvc.perform(post("/exercises")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(exerciseDTO.id()))
                .andExpect(jsonPath("$.name").value(exerciseDTO.name()))
                .andExpect(jsonPath("$.description").value(exerciseDTO.description()))
                .andExpect(jsonPath("$.muscle").value(exerciseDTO.muscle()));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void  create_returns400_whenRequestIsInvalid() throws Exception {
        ExerciseRequest request = new ExerciseRequest("", "", "");
        mockMvc.perform(post("/exercises")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/exercises"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getAll_returns200_whenAuthenticated() throws Exception {
        ExerciseDTO exerciseDTO = new ExerciseDTO(1L,"test", "test", "test");
        when(exerciseService.getAll()).thenReturn(List.of(exerciseDTO));

        mockMvc.perform(get("/exercises"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("test"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getByID_returns200_whenAuthenticated() throws Exception {
        ExerciseDTO exerciseDTO = new ExerciseDTO(1L,"test", "test", "test");
        when(exerciseService.getByID(1L)).thenReturn(exerciseDTO);
        mockMvc.perform(get("/exercises/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(exerciseDTO.id()))
                .andExpect(jsonPath("$.name").value(exerciseDTO.name()))
                .andExpect(jsonPath("$.description").value(exerciseDTO.description()));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getByID_returns404_whenNotFound() throws Exception {
        when(exerciseService.getByID(1L)).thenThrow(new ResourceNotFoundException("Exercise not found with id: 1"));
        mockMvc.perform(get("/exercises/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/exercises/1"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void  delete_returns204_whenAuthenticated() throws Exception {
        mockMvc.perform(delete("/exercises/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void delete_returns409_whenExerciseIsUsedByAnActiveRoutine() throws Exception {
        doThrow(new ResourceInUseException("Exercise is used by an active routine"))
                .when(exerciseService).delete(1L);

        mockMvc.perform(delete("/exercises/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("RESOURCE_IN_USE"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PATCH", "DELETE"})
    @WithMockUser(authorities = "USER")
    void  modify_returns403_whenRoleIsUser(String method) throws Exception {
        var request = request(HttpMethod.valueOf(method), "/exercises/1");
        if ("PATCH".equals(method)) {
            var body = new ExerciseRequest("test", "test", "test");
            request.contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }

        mockMvc.perform(request)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"))
                .andExpect(jsonPath("$.status").value(403));

        verifyNoInteractions(exerciseService);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void  update_returns200_whenAuthenticated() throws Exception {
        ExerciseRequest request = new ExerciseRequest("test", "test", "test");
        ExerciseDTO exerciseDTO = new ExerciseDTO(1L,"test", "test", "test");

        when(exerciseService.update(1L, request)).thenReturn(exerciseDTO);

        mockMvc.perform(patch("/exercises/1")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(request.name()))
                .andExpect(jsonPath("$.description").value(request.description()))
                .andExpect(jsonPath("$.muscle").value(request.muscle()));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void  update_returns400_whenRequestIsInvalid() throws Exception {
        ExerciseRequest request = new ExerciseRequest("", "", "");

        mockMvc.perform(patch("/exercises/1")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/exercises/1"));
    }


    @Test
    @WithMockUser(authorities = "USER")
    void  getByID_returns405_whenNotSupportedHttpMethodIsSent() throws Exception {

        mockMvc.perform(post("/exercises/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value("Request method 'POST' is not supported"))
                .andExpect(jsonPath("$.path").value("/exercises/1"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getByID_returns400_whenTypeMismatchOnParam() throws Exception {

        mockMvc.perform(get("/exercises/aaa"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Error on param 'id'. Type mismatch"))
                .andExpect(jsonPath("$.path").value("/exercises/aaa"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void  getByID_returns500_whenUnknownError() throws Exception {
        when(exerciseService.getByID(1L)).thenThrow(new RuntimeException("error"));

        mockMvc.perform(get("/exercises/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.path").value("/exercises/1"));
    }
}
