package com.joaquin_roldan.trainup_v2.unit.service;

import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseRequest;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateFieldException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceInUseException;
import com.joaquin_roldan.trainup_v2.model.Exercise;
import com.joaquin_roldan.trainup_v2.repository.ExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineExerciseRepository;
import com.joaquin_roldan.trainup_v2.service.impl.ExerciseServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExerciseServiceImplTest {

    @Mock
    private ExerciseRepository exerciseRepo;

    @Mock
    private RoutineExerciseRepository routineExerciseRepository;

    @InjectMocks
    private ExerciseServiceImpl exerciseService;

    @Test
    void create_shouldReturnExercise_WhenDataIsValid(){
        ExerciseRequest exerciseRequest = new ExerciseRequest("exercise1", "exercise for biceps", "biceps");
        Exercise mockExercise = Exercise.builder().id(1L).name("exercise1").description( "exercise for biceps").muscle("biceps").build();

        when(exerciseRepo.saveAndFlush(any(Exercise.class))).thenReturn(mockExercise);

        ExerciseDTO result = exerciseService.create(exerciseRequest);

        assertNotNull(result);
        assertEquals("exercise1", result.name());
        verify(exerciseRepo, times(1)).saveAndFlush(any(Exercise.class));
    }

    @Test
    void create_shouldThrowDuplicateFieldException_WhenNameAlreadyExists(){
        ExerciseRequest exerciseRequest = new ExerciseRequest("exercise1", "exercise for biceps", "biceps");

        when(exerciseRepo.saveAndFlush(any())).thenThrow(DataIntegrityViolationException.class);

        DuplicateFieldException ex = assertThrows(
                DuplicateFieldException.class,
                ()->exerciseService.create(exerciseRequest)
        );

        assertEquals("Name 'exercise1' already in use", ex.getMessage());
        verify(exerciseRepo, never()).save(any());
    }


    @Test
    void getByID_shouldReturnExercise_WhenIDExists(){
        Exercise mockExercise = Exercise.builder().id(1L).name("exercise1").description( "exercise for biceps").muscle("biceps").build();
        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockExercise));
        ExerciseDTO result = exerciseService.getByID(1L);

        assertNotNull(result);
        assertEquals("exercise1", result.name());
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
    }

    @Test
    void getByID_shouldThrowResourceNotFoundException_WhenIDDoesNotExists(){
        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                ()-> exerciseService.getByID(1L));

        assertEquals("Exercise not found with id: 1", exception.getMessage());
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
    }

    @Test
    void getAll_shouldReturnListOfExerciseDTO(){
        Exercise mockExercise = Exercise.builder().id(1L).name("exercise1").description( "exercise for biceps").muscle("biceps").build();

        when(exerciseRepo.findAllByDeletedAtIsNull()).thenReturn(List.of(mockExercise));

        List<ExerciseDTO> result = exerciseService.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("exercise1", result.get(0).name());
        verify(exerciseRepo, times(1)).findAllByDeletedAtIsNull();
    }

    @Test
    void update_shouldOnlyUpdateName_WhenOnlyNameIsGiven(){
        Exercise mockExercise = Exercise.builder().id(1L).name("old name").description( "old desc").muscle("old muscle").build();
        ExerciseRequest exerciseRequest = ExerciseRequest.builder().name("new name").build();

        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockExercise));
        when(exerciseRepo.saveAndFlush(any(Exercise.class))).thenReturn(mockExercise);

        exerciseService.update(1L, exerciseRequest);

        assertNotNull(mockExercise);
        assertEquals("new name", mockExercise.getName());
        assertEquals("old desc", mockExercise.getDescription());
        assertEquals("old muscle", mockExercise.getMuscle());
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(exerciseRepo, times(1)).saveAndFlush(mockExercise);
    }

    @Test
    void update_shouldMaintainName_WhenSameName(){
        Exercise mockExercise = Exercise.builder().id(1L).name("same name").description( "old desc").muscle("old muscle").build();
        ExerciseRequest exerciseRequest = ExerciseRequest.builder().name("same name").build();

        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockExercise));
        when(exerciseRepo.saveAndFlush(any(Exercise.class))).thenReturn(mockExercise);

        exerciseService.update(1L, exerciseRequest);

        assertNotNull(mockExercise);
        assertEquals("same name", mockExercise.getName());
        assertEquals("old desc", mockExercise.getDescription());
        assertEquals("old muscle", mockExercise.getMuscle());
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(exerciseRepo, times(1)).saveAndFlush(mockExercise);
    }


    @Test
    void update_shouldThrowDuplicateFieldException_WhenNameAlreadyInUse(){
        Exercise mockExercise = Exercise.builder().build();
        ExerciseRequest exerciseRequest = ExerciseRequest.builder().name("new name").build();

        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockExercise));
        when(exerciseRepo.saveAndFlush(any())).thenThrow(DataIntegrityViolationException.class);

        DuplicateFieldException ex = assertThrows( DuplicateFieldException.class ,
                ()->  exerciseService.update(1L, exerciseRequest));

        assertEquals("Name 'new name' already in use", ex.getMessage());
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(exerciseRepo, times(1)).saveAndFlush(any());
    }

    @Test
    void update_shouldOnlyUpdateDescription_WhenOnlyDescriptionIsGiven(){
        Exercise mockExercise = Exercise.builder().id(1L).name("old name").description( "old desc").muscle("old muscle").build();
        ExerciseRequest exerciseRequest = ExerciseRequest.builder().description("new desc").build();

        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockExercise));
        when(exerciseRepo.saveAndFlush(any(Exercise.class))).thenReturn(mockExercise);

        exerciseService.update(1L, exerciseRequest);

        assertNotNull(mockExercise);
        assertEquals("old name", mockExercise.getName());
        assertEquals("new desc", mockExercise.getDescription());
        assertEquals("old muscle", mockExercise.getMuscle());
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(exerciseRepo, times(1)).saveAndFlush(mockExercise);
    }

    @Test
    void update_shouldOnlyUpdateMuscle_WhenOnlyMuscleIsGiven(){
        Exercise mockExercise = Exercise.builder().id(1L).name("old name").description( "old desc").muscle("old muscle").build();
        ExerciseRequest exerciseRequest = ExerciseRequest.builder().muscle("new muscle").build();

        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockExercise));
        when(exerciseRepo.saveAndFlush(any(Exercise.class))).thenReturn(mockExercise);

        exerciseService.update(1L, exerciseRequest);

        assertNotNull(mockExercise);
        assertEquals("old name", mockExercise.getName());
        assertEquals("old desc", mockExercise.getDescription());
        assertEquals("new muscle", mockExercise.getMuscle());
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(exerciseRepo, times(1)).saveAndFlush(mockExercise);
    }

    @Test
    void update_shouldThrowResourceNotFoundException_WhenIDDoesNotExists(){
        ExerciseRequest exerciseRequest = ExerciseRequest.builder().build();

        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                ()-> exerciseService.update(1L, exerciseRequest)
        );

        assertEquals("Exercise not found with id: 1", ex.getMessage());
        verify(exerciseRepo, never()).saveAndFlush(any());
    }


    @Test
    void delete_shouldArchiveExercise_WhenNoActiveRoutineUsesIt(){
        Exercise exercise = Exercise.builder().id(1L).build();
        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(exercise));
        exerciseService.delete(1L);
        assertNotNull(exercise.getDeletedAt());
        verify(exerciseRepo).save(exercise);
        verify(exerciseRepo, never()).deleteById(any());
    }

    @Test
    void delete_shouldRejectExercise_WhenAnActiveRoutineUsesIt(){
        Exercise exercise = Exercise.builder().id(1L).build();
        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(exercise));
        when(routineExerciseRepository.existsByExerciseIdAndRoutineDeletedAtIsNull(1L)).thenReturn(true);

        assertThrows(ResourceInUseException.class, () -> exerciseService.delete(1L));

        assertNull(exercise.getDeletedAt());
        verify(exerciseRepo, never()).save(any());
        verify(exerciseRepo, never()).deleteById(any());
    }

    @Test
    void delete_shouldThrowResourceNotFoundException_WhenIDDoesNotExists(){
        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                ()-> exerciseService.delete(1L));

        assertEquals("Exercise not found with id: 1", ex.getMessage());
    }
}
