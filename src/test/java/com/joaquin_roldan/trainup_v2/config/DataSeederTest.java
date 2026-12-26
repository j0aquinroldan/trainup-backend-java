package com.joaquin_roldan.trainup_v2.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import com.joaquin_roldan.trainup_v2.service.ExerciseService;
import com.joaquin_roldan.trainup_v2.service.ExerciseTrackingService;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private UserService userService;
    @Mock
    private ExerciseService exerciseService;
    @Mock
    private RoutineService routineService;
    @Mock
    private RoutineTrackingService routineTrackingService;
    @Mock
    private ExerciseTrackingService exerciseTrackingService;

    @Test
    void run_seedsCatalogAndDemoHistoryFromJson() {
        when(userService.existsByEmail(anyString())).thenReturn(false);
        when(userService.createAdminUser(any())).thenAnswer(invocation ->
                userDTO(invocation.getArgument(0), Role.ADMIN));
        when(userService.createUser(any())).thenAnswer(invocation ->
                userDTO(invocation.getArgument(0), Role.USER));
        when(exerciseService.getAll()).thenReturn(List.of());
        when(routineService.getAll()).thenReturn(List.of());
        when(routineTrackingService.getRoutinesByUser(eq(50L), any())).thenReturn(List.of());

        AtomicLong exerciseIds = new AtomicLong(1L);
        when(exerciseService.create(any(ExerciseRequest.class))).thenAnswer(invocation -> {
            ExerciseRequest request = invocation.getArgument(0);
            return new ExerciseDTO(exerciseIds.getAndIncrement(), request.name(), request.description(), request.muscle());
        });

        AtomicLong routineIds = new AtomicLong(10L);
        Map<Long, RoutineDTO> routines = new HashMap<>();
        when(routineService.create(any(RoutineRequest.class))).thenAnswer(invocation -> {
            RoutineRequest request = invocation.getArgument(0);
            RoutineDTO routine = new RoutineDTO(routineIds.getAndIncrement(), request.name(), request.description(),
                    request.category(), request.difficulty(), List.of());
            routines.put(routine.id(), routine);
            return routine;
        });
        when(routineService.addExercise(anyLong(), any())).thenAnswer(invocation ->
                routines.get(invocation.getArgument(0)));
        when(routineTrackingService.create(eq(50L), anyLong())).thenAnswer(invocation -> {
            Long routineId = invocation.getArgument(1);
            return new RoutineTrackingDTO(100L + routineId, routines.get(routineId), null, null, WorkoutStatus.PENDING);
        });

        DataSeeder seeder = new DataSeeder(new ObjectMapper(), userService, exerciseService, routineService,
                routineTrackingService, exerciseTrackingService, "admin@trainup.local", "secret", "demo-secret");
        seeder.run(new DefaultApplicationArguments(new String[0]));

        verify(userService).createAdminUser(argThat(request ->
                request.email().equals("admin@trainup.local")
                        && request.password().equals("secret")
                        && request.displayName().equals("Trainup Admin")));
        verify(userService).createUser(argThat(request -> request.password().equals("demo-secret")));
        verify(exerciseService, times(5)).create(any(ExerciseRequest.class));
        verify(routineService, times(3)).create(any(RoutineRequest.class));
        verify(routineService, times(8)).addExercise(anyLong(), any());
        verify(routineTrackingService, times(3)).create(eq(50L), anyLong());
        verify(exerciseTrackingService).completeRoutine(110L, 50L);
    }

    private static UserDTO userDTO(CreateUserDto request, Role role) {
        return new UserDTO(50L, request.displayName(), request.email(), role, List.of());
    }
}
