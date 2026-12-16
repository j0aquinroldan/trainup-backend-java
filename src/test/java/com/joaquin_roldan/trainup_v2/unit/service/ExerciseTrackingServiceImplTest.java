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

import java.util.Optional;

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
    void complete_throwsIllegalArgumentException_whenUserIsNotOwner(){
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.of(getExerciseTracking(2L)));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, ()-> exerciseTrackingService.complete(1L,1L));
        assertEquals("User does not have permission to complete this exercise", ex.getMessage());
        verifyNoInteractions(routineTrackingService);
    }

    @Test
    void complete_marksExerciseTrackingAsCompleted(){
        ExerciseTracking exerciseTracking = mock(ExerciseTracking.class);
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.of(getExerciseTracking(1L)));
//        exerciseTrackingService.complete(1L,1L);

        assertDoesNotThrow(() -> exerciseTrackingService.complete(1L,1L));
        verify(exerciseTrackingRepository, times(1)).findById(1L);
        verify(exerciseTracking, times(1)).setCompleted(true);
        verify(routineTrackingService, times(1)).updateStatus(any());
    }

    @Test
    void uncomplete_throwsResourceNotFoundException_whenExerciseTrackingNotExists(){
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, ()-> exerciseTrackingService.uncomplete(1L,1L));
        assertEquals("Exercise tracking not found with id 1", ex.getMessage());
        verifyNoInteractions(routineTrackingService);
    }

    @Test
    void uncomplete_throwsIllegalArgumentException_whenUserIsNotOwner(){
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.of(getExerciseTracking(2L)));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, ()-> exerciseTrackingService.uncomplete(1L,1L));
        assertEquals("User does not have permission to complete this exercise", ex.getMessage());
        verifyNoInteractions(routineTrackingService);
    }

    @Test
    void uncomplete_marksExerciseTrackingAsUncompleted(){
        ExerciseTracking exerciseTracking = mock(ExerciseTracking.class);
        when(exerciseTrackingRepository.findById(1L)).thenReturn(Optional.of(getExerciseTracking(1L)));
//        exerciseTrackingService.uncomplete(1L,1L);

        assertDoesNotThrow(() -> exerciseTrackingService.uncomplete(1L,1L));
        verify(exerciseTrackingRepository, times(1)).findById(1L);
        verify(exerciseTracking, times(1)).setCompleted(false);
        verify(routineTrackingService, times(1)).updateStatus(any());
    }


    private ExerciseTracking getExerciseTracking(Long ownerId) {
        User user = User.builder().id(ownerId).build();

        RoutineTracking routineTracking = new RoutineTracking();
        routineTracking.setUser(user);

        return ExerciseTracking.builder().routineTracking(routineTracking).build();
    }


}
