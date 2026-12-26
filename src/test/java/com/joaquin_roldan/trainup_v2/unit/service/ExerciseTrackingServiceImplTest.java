package com.joaquin_roldan.trainup_v2.unit.service;

import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.ExerciseTracking;
import com.joaquin_roldan.trainup_v2.model.RoutineTracking;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.repository.ExerciseTrackingRepository;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import com.joaquin_roldan.trainup_v2.service.impl.ExerciseTrackingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExerciseTrackingServiceImplTest {

    @Mock
    private ExerciseTrackingRepository exerciseTrackingRepository;

    @Mock
    private RoutineTrackingService routineTrackingService;

    @InjectMocks
    private ExerciseTrackingServiceImpl exerciseTrackingService;


    @Test
    void complete_throwsResourceNotFoundException_whenExerciseTrackingNotExists(){
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, ()-> exerciseTrackingService.complete(1L,1L));
        assertEquals("Exercise tracking not found with id 1", ex.getMessage());
        verifyNoInteractions(routineTrackingService);

    }

    @Test
    void complete_throwsAccessDeniedException_whenUserIsNotOwner(){
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.of(getExerciseTracking(2L)));
        AccessDeniedException ex = assertThrows(AccessDeniedException.class, ()-> exerciseTrackingService.complete(1L,1L));
        assertEquals("User does not have permission to complete this exercise", ex.getMessage());
        verifyNoInteractions(routineTrackingService);
    }

    @Test
    void complete_marksExerciseTrackingAsCompleted(){
        ExerciseTracking exerciseTracking = getExerciseTracking(1L);
        exerciseTracking.setCompleted(false);
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.of(exerciseTracking));
//        exerciseTrackingService.complete(1L,1L);

        assertDoesNotThrow(() -> exerciseTrackingService.complete(1L,1L));
        verify(exerciseTrackingRepository, times(1)).findById(1L);
        assertTrue(exerciseTracking.isCompleted());
        verify(routineTrackingService, times(1)).updateStatus(any());
    }

    @Test
    void completeRoutine_marksAllExercisesCompletedAndUpdatesStatus() {
        RoutineTracking tracking = new RoutineTracking();
        tracking.setUser(User.builder().id(1L).build());
        ExerciseTracking firstExercise = ExerciseTracking.builder().routineTracking(tracking).build();
        ExerciseTracking secondExercise = ExerciseTracking.builder().routineTracking(tracking).build();
        when(exerciseTrackingRepository.findAllByRoutineTracking_Id(10L))
                .thenReturn(List.of(firstExercise, secondExercise));

        exerciseTrackingService.completeRoutine(10L, 1L);

        assertTrue(firstExercise.isCompleted());
        assertTrue(secondExercise.isCompleted());
        verify(routineTrackingService).updateStatus(tracking);
    }

    @Test
    void completeRoutine_rejectsTrackingOwnedByAnotherUser() {
        RoutineTracking tracking = new RoutineTracking();
        tracking.setUser(User.builder().id(2L).build());
        when(exerciseTrackingRepository.findAllByRoutineTracking_Id(10L))
                .thenReturn(List.of(ExerciseTracking.builder().routineTracking(tracking).build()));

        assertThrows(AccessDeniedException.class, () -> exerciseTrackingService.completeRoutine(10L, 1L));

        verifyNoInteractions(routineTrackingService);
    }

    @Test
    void uncomplete_throwsResourceNotFoundException_whenExerciseTrackingNotExists(){
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, ()-> exerciseTrackingService.uncomplete(1L,1L));
        assertEquals("Exercise tracking not found with id 1", ex.getMessage());
        verifyNoInteractions(routineTrackingService);
    }

    @Test
    void uncomplete_throwsAccessDeniedException_whenUserIsNotOwner(){
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.of(getExerciseTracking(2L)));
        AccessDeniedException ex = assertThrows(AccessDeniedException.class, ()-> exerciseTrackingService.uncomplete(1L,1L));
        assertEquals("User does not have permission to uncomplete this exercise", ex.getMessage());
        verifyNoInteractions(routineTrackingService);
    }

    @Test
    void uncomplete_marksExerciseTrackingAsUncompleted(){
        ExerciseTracking exerciseTracking = getExerciseTracking(1L);
        exerciseTracking.setCompleted(true);
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.of(exerciseTracking));
//        exerciseTrackingService.uncomplete(1L,1L);

        assertDoesNotThrow(() -> exerciseTrackingService.uncomplete(1L,1L));
        verify(exerciseTrackingRepository, times(1)).findById(1L);
        assertFalse(exerciseTracking.isCompleted());
        verify(routineTrackingService, times(1)).updateStatus(any());
    }


    private ExerciseTracking getExerciseTracking(Long ownerId) {
        User user = User.builder().id(ownerId).build();

        RoutineTracking routineTracking = new RoutineTracking();
        routineTracking.setUser(user);

        return ExerciseTracking.builder().routineTracking(routineTracking).build();
    }


}
