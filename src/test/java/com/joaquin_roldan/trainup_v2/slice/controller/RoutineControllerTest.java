package com.joaquin_roldan.trainup_v2.slice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joaquin_roldan.trainup_v2.config.SecurityConfig;
import com.joaquin_roldan.trainup_v2.controller.RoutineController;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.CreateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.RoutineExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.UpdateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import com.joaquin_roldan.trainup_v2.service.TokenService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoutineController.class)
@Import(SecurityConfig.class)
public class RoutineControllerTest {

    @MockitoBean
    RoutineService routineService;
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
    void create_returns403_whenRoleIsUser() throws Exception {
        RoutineRequest request = new RoutineRequest("test", "test", "test",
                Difficulty.EASY);
        mockMvc.perform(post("/routines")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_returns401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/routines"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void create_returns200_whenRoleIsAdminAndRequestIsValid() throws Exception {
        RoutineDTO routineDTO = new RoutineDTO(1L, "test", "test", "test",
                Difficulty.EASY, List.of());
        RoutineRequest request = new RoutineRequest("test", "test", "test",
                Difficulty.EASY);
        when(routineService.create(any(RoutineRequest.class))).thenReturn(routineDTO);

        mockMvc.perform(post("/routines")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(routineDTO.id()))
                .andExpect(jsonPath("$.name").value(routineDTO.name()))
                .andExpect(jsonPath("$.description").value(routineDTO.description()));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void create_returns400_whenRequestIsInvalid() throws Exception {
        RoutineRequest request = new RoutineRequest("", "", "",
                Difficulty.EASY);

        mockMvc.perform(post("/routines")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/routines"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void getAll_returns200_whenAuthenticated() throws Exception {
        RoutineDTO routineDTO = new RoutineDTO(1L, "test1", "desc1", "cat1", Difficulty.EASY, List.of());
        when(routineService.getAll()).thenReturn(List.of(routineDTO));

        mockMvc.perform(get("/routines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("test1"));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void getByID_returns200_whenAuthenticated() throws Exception {
        RoutineDTO routineDTO = new RoutineDTO(1L, "test1", "desc1", "cat1", Difficulty.EASY, List.of());
        when(routineService.getByID(1L)).thenReturn(routineDTO);
        mockMvc.perform(get("/routines/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(routineDTO.id()))
                .andExpect(jsonPath("$.name").value(routineDTO.name()))
                .andExpect(jsonPath("$.description").value(routineDTO.description()));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void delete_returns204_whenAuthenticated() throws Exception {
        mockMvc.perform(delete("/routines/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "USER")
    void delete_returns403_whenRoleIsUser() throws Exception {
        mockMvc.perform(delete("/routines/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"))
                .andExpect(jsonPath("$.status").value(403));

        verifyNoInteractions(routineService);
    }

    @Test
    @WithMockUser(authorities = "USER")
    void update_returns403_whenRoleIsUser() throws Exception {
        RoutineRequest request = new RoutineRequest("edited", "edited", "edited",
                Difficulty.EASY);

        mockMvc.perform(patch("/routines/1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"))
                .andExpect(jsonPath("$.status").value(403));

        verifyNoInteractions(routineService);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void update_returns200_whenAuthenticated() throws Exception {
        RoutineRequest request = new RoutineRequest("edited", "edited", "edited",
                Difficulty.EASY);
        RoutineDTO routineDTO = new RoutineDTO(1L, "edited", "edited", "edited",
                Difficulty.EASY, List.of());

        when(routineService.update(1L, request)).thenReturn(routineDTO);

        mockMvc.perform(patch("/routines/1")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(request.name()))
                .andExpect(jsonPath("$.description").value(request.description()))
                .andExpect(jsonPath("$.category").value(request.category()));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void update_returns400_whenRequestIsInvalid() throws Exception {
        RoutineRequest request = new RoutineRequest("", "", "",
                Difficulty.EASY);

        mockMvc.perform(patch("/routines/1")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/routines/1"));
    }

    @ParameterizedTest
    @CsvSource({
            "POST, /routines/1/exercises",
            "PATCH, /routines/1/exercises/1",
            "DELETE, /routines/1/exercises/1"
    })
    @WithMockUser(authorities = "USER")
    void modifyExercises_returns403_whenRoleIsUser(String method, String path) throws Exception {
        var request = request(HttpMethod.valueOf(method), path);
        if ("POST".equals(method)) {
            var body = new CreateRoutineExerciseRequest(1L, 1,1,1);
            request.contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        } else if ("PATCH".equals(method)) {
            var body = new UpdateRoutineExerciseRequest(2,2,2);
            request.contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }

        mockMvc.perform(request)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"))
                .andExpect(jsonPath("$.status").value(403));

        verifyNoInteractions(routineService);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void addExercise_returns201_whenAuthenticated() throws Exception {
        CreateRoutineExerciseRequest request = new CreateRoutineExerciseRequest(1L, 1,1,1);
        RoutineDTO routineDTO = new RoutineDTO(1L, "test", "test", "test",
                Difficulty.EASY, List.of());
        when(routineService.addExercise(1L, request)).thenReturn(routineDTO);

        mockMvc.perform(post("/routines/1/exercises")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void addExercise_returns400_whenRequestIsInvalid() throws Exception {
        CreateRoutineExerciseRequest request = new CreateRoutineExerciseRequest(1L, 0,0,0);

        mockMvc.perform(post("/routines/1/exercises")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/routines/1/exercises"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void updateExercise_returns200_whenAuthenticated() throws Exception {
        UpdateRoutineExerciseRequest request = new UpdateRoutineExerciseRequest(2,2,2);
        RoutineExerciseDTO dto = new RoutineExerciseDTO(1L, mock(ExerciseDTO.class),2,2,2);
        when(routineService.updateExercise(1L,1L, request)).thenReturn(dto);

        mockMvc.perform(patch("/routines/1/exercises/1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void updateExercise_returns400_whenRequestIsInvalid() throws Exception {
        UpdateRoutineExerciseRequest request = new UpdateRoutineExerciseRequest(0,0,0);

        mockMvc.perform(patch("/routines/1/exercises/1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/routines/1/exercises/1"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void removeExercise_returns204_whenAuthenticated() throws Exception {
        mockMvc.perform(delete("/routines/1/exercises/1"))
                .andExpect(status().isNoContent());
    }


    @Test
    @WithMockUser(authorities = "ADMIN")
    void removeExercise_returns405_whenNotSupportedHttpMethodIsSent() throws Exception {

        mockMvc.perform(post("/routines/1/exercises/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value("Request method 'POST' is not supported"))
                .andExpect(jsonPath("$.path").value("/routines/1/exercises/1"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void removeExercise_returns400_whenTypeMismatchOnParam() throws Exception {

        mockMvc.perform(delete("/routines/aaa/exercises/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Error on param 'id'. Type mismatch"))
                .andExpect(jsonPath("$.path").value("/routines/aaa/exercises/1"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void removeExercise_returns500_whenUnknownError() throws Exception {
        doThrow(new RuntimeException("error")).when(routineService).removeExercise(1L,1L);

        mockMvc.perform(delete("/routines/1/exercises/1")
                        .with(csrf()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.path").value("/routines/1/exercises/1"));
    }
}