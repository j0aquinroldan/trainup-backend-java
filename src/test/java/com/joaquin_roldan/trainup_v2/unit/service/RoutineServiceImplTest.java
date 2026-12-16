package com.joaquin_roldan.trainup_v2.unit.service;


import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.CreateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.RoutineExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.UpdateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.exceptions.BadRequestException;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateFieldException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Exercise;
import com.joaquin_roldan.trainup_v2.model.Routine;
import com.joaquin_roldan.trainup_v2.model.RoutineExercise;
import com.joaquin_roldan.trainup_v2.repository.ExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineRepository;
import com.joaquin_roldan.trainup_v2.service.impl.RoutineServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoutineServiceImplTest {

    @Mock
    RoutineRepository routineRepo;
    @Mock
    private ExerciseRepository exerciseRepo;
    @Mock
    private RoutineExerciseRepository routineExerciseRepo;
    @InjectMocks
    RoutineServiceImpl routineService;

    private static Routine createDefaultRoutine() {
        return Routine.builder().id(1L).name("routine1").description("old description").category("old category").difficulty(Difficulty.EASY).build();
    }

    @Test
    void create_shouldReturnRoutine_WhenDataIsValid(){
        RoutineRequest routineRequest = new RoutineRequest("routine1","old description", "old category", Difficulty.EASY);
        Routine mockRoutine = createDefaultRoutine();

        when(routineRepo.saveAndFlush(any(Routine.class))).thenReturn(mockRoutine);

        RoutineDTO result = routineService.create(routineRequest);

        assertNotNull(result);
        assertEquals("routine1", result.name());
        assertEquals(1L, result.id());
        verify(routineRepo, times(1)).saveAndFlush(any(Routine.class));
    }

    @Test
    void create_shouldThrowDuplicateFieldException_WhenNameAlreadyExists(){
        RoutineRequest routineRequest = new RoutineRequest("routine1","old description", "old category", Difficulty.EASY);

        when(routineRepo.saveAndFlush(any())).thenThrow(DataIntegrityViolationException.class);

        DuplicateFieldException ex = assertThrows(
                DuplicateFieldException.class,
                ()-> routineService.create(routineRequest)
        );

        assertEquals("Name 'routine1' already in use", ex.getMessage());
        verify(routineRepo, times(1)).saveAndFlush(any());
    }


    @Test
    void getByID_shouldReturnRoutine_WhenIDExists(){
        Routine mockRoutine = createDefaultRoutine();
        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockRoutine));
        RoutineDTO result = routineService.getByID(1L);

        assertNotNull(result);
        assertEquals("routine1", result.name());
        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
    }

    @Test
    void getByID_shouldThrowResourceNotFoundException_WhenIDDoesNotExists(){
        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                ()-> routineService.getByID(1L));

        assertEquals("Routine not found with id: 1", exception.getMessage());
        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
    }

    @Test
    void getAll_shouldReturnListOfRoutineDTO(){
        Routine mockRoutine = createDefaultRoutine();

        when(routineRepo.findAllByDeletedAtIsNull()).thenReturn(List.of(mockRoutine));

        List<RoutineDTO> result = routineService.getAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("routine1", result.get(0).name());
        verify(routineRepo, times(1)).findAllByDeletedAtIsNull();
    }

    @Test
    void update_shouldOnlyUpdateName_WhenOnlyNameIsGiven(){
        Routine mockRoutine = createDefaultRoutine();
        RoutineRequest routineRequest = RoutineRequest.builder().name("new name").build();

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockRoutine));

        routineService.update(1L, routineRequest);

        assertNotNull(mockRoutine);
        assertEquals("new name", mockRoutine.getName());
        assertEquals("old description", mockRoutine.getDescription());
        assertEquals("old category", mockRoutine.getCategory());
        assertEquals(Difficulty.EASY, mockRoutine.getDifficulty());
        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(routineRepo, times(1)).saveAndFlush(mockRoutine);
    }

    @Test
    void update_shouldMaintainName_WhenSameName(){
        Routine mockRoutine = createDefaultRoutine();
        RoutineRequest routineRequest = RoutineRequest.builder().name("routine1").build();

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockRoutine));

        routineService.update(1L, routineRequest);

        assertNotNull(mockRoutine);
        assertEquals("routine1", mockRoutine.getName());
        assertEquals("old description", mockRoutine.getDescription());
        assertEquals("old category", mockRoutine.getCategory());
        assertEquals(Difficulty.EASY, mockRoutine.getDifficulty());
        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(routineRepo, times(1)).saveAndFlush(mockRoutine);
    }


    @Test
    void update_shouldThrowDuplicateFieldException_WhenNameAlreadyInUse(){
        Routine mockRoutine = createDefaultRoutine();
        RoutineRequest routineRequest = RoutineRequest.builder().name("new name").build();

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockRoutine));
        when(routineRepo.saveAndFlush(any())).thenThrow(DataIntegrityViolationException.class);

        DuplicateFieldException ex = assertThrows( DuplicateFieldException.class ,
                ()->  routineService.update(1L, routineRequest));

        assertEquals("Name 'new name' already in use", ex.getMessage());
        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(routineRepo, times(1)).saveAndFlush(any());
    }

    @Test
    void update_shouldOnlyUpdateDescription_WhenOnlyDescriptionIsGiven(){
        Routine mockRoutine = createDefaultRoutine();
        RoutineRequest routineRequest = RoutineRequest.builder().description("new desc").build();

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockRoutine));
        routineService.update(1L, routineRequest);

        assertNotNull(mockRoutine);
        assertEquals("routine1", mockRoutine.getName());
        assertEquals("new desc", mockRoutine.getDescription());
        assertEquals("old category", mockRoutine.getCategory());
        assertEquals(Difficulty.EASY, mockRoutine.getDifficulty());
        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(routineRepo, times(1)).saveAndFlush(mockRoutine);
    }

    @Test
    void update_shouldOnlyUpdateCategory_WhenOnlyCategoryIsGiven(){
        Routine mockRoutine = createDefaultRoutine();
        RoutineRequest routineRequest = RoutineRequest.builder().category("new category").build();

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockRoutine));
        routineService.update(1L, routineRequest);

        assertNotNull(mockRoutine);
        assertEquals("routine1", mockRoutine.getName());
        assertEquals("old description", mockRoutine.getDescription());
        assertEquals("new category", mockRoutine.getCategory());
        assertEquals(Difficulty.EASY, mockRoutine.getDifficulty());
        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(routineRepo, times(1)).saveAndFlush(mockRoutine);
    }

    @Test
    void update_shouldOnlyUpdateDifficulty_WhenOnlyCategoryIsGiven(){
        Routine mockRoutine = createDefaultRoutine();
        RoutineRequest routineRequest = RoutineRequest.builder().difficulty(Difficulty.HARD).build();

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockRoutine));
        routineService.update(1L, routineRequest);

        assertNotNull(mockRoutine);
        assertEquals("routine1", mockRoutine.getName());
        assertEquals("old description", mockRoutine.getDescription());
        assertEquals("old category", mockRoutine.getCategory());
        assertEquals(Difficulty.HARD, mockRoutine.getDifficulty());
        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(routineRepo, times(1)).saveAndFlush(mockRoutine);
    }


    @Test
    void update_shouldThrowResourceNotFoundException_WhenIDDoesNotExists(){
        RoutineRequest routineRequest = RoutineRequest.builder().build();

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                ()-> routineService.update(1L, routineRequest)
        );

        assertEquals("Routine not found with id: 1", ex.getMessage());
        verify(routineRepo, never()).save(any());
    }


    @Test
    void delete_shouldArchiveRoutineAndKeepExercises_WhenIdExists(){
        Routine routine = createDefaultRoutine();
        RoutineExercise relation = RoutineExercise.builder().routine(routine).build();
        routine.addExercise(relation);
        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(routine));
        routineService.delete(1L);
        assertNotNull(routine.getDeletedAt());
        assertEquals(List.of(relation), routine.getExercises());
        verify(routineRepo).save(routine);
        verify(routineRepo, never()).deleteById(any());
    }

    @Test
    void delete_shouldThrowResourceNotFoundException_WhenIDDoesNotExists(){
        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                ()-> routineService.delete(1L));

        assertEquals("Routine not found with id: 1", ex.getMessage());
    }

    @Test
    void addExercise_addsExercise_WhenDataIsValid(){
        Routine mockRoutine = createDefaultRoutine();
        Exercise mockExercise = Exercise.builder().id(1L).name("exercise1").description( "exercise for biceps").muscle("biceps").build();
        CreateRoutineExerciseRequest request = new CreateRoutineExerciseRequest(1L, 2, 3,1);


        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.ofNullable(mockRoutine));
        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(mockExercise));

        RoutineDTO routineDTO = routineService.addExercise(1L,request);

        assertNotNull(mockRoutine);
        assertEquals(mockExercise, mockRoutine.getExercises().get(0).getExercise());
        assertEquals(mockRoutine, mockRoutine.getExercises().get(0).getRoutine());

        assertEquals(mockExercise.getName(), routineDTO.exercises().get(0).exercise().name());

        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(routineRepo, times(1)).save(mockRoutine);

    }

    @Test
    void addExercise_throwsResourceNotFoundException_WhenRoutineNotExists(){
        CreateRoutineExerciseRequest request = new CreateRoutineExerciseRequest(1L, 2, 3,1);

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =assertThrows(ResourceNotFoundException.class,
                ()->  routineService.addExercise(1L,request));

        assertEquals("Routine not found with id: 1", ex.getMessage());

        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verifyNoInteractions(exerciseRepo);
        verifyNoMoreInteractions(routineRepo);

    }

    @Test
    void addExercise_throwsBadRequestException_WhenExerciseNotExists(){
        Routine routine = createDefaultRoutine();
        CreateRoutineExerciseRequest request = new CreateRoutineExerciseRequest(1L, 2, 3,1);

        when(routineRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(routine));
        when(exerciseRepo.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.empty());

        BadRequestException ex =assertThrows(BadRequestException.class,
                ()->  routineService.addExercise(1L,request));

        assertEquals("Exercise with ID '1' does not exist", ex.getMessage());

        verify(routineRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verify(exerciseRepo, times(1)).findByIdAndDeletedAtIsNull(1L);
        verifyNoMoreInteractions(exerciseRepo);
        verifyNoMoreInteractions(routineRepo);

    }

    @Test
    void updateExercise_ReturnsExerciseWithUpdatedReps_WhenOnlyRepsAreSent(){
        Routine routine = createDefaultRoutine();
        Exercise exercise = Exercise.builder().id(1L).name("exercise1").description( "exercise for biceps").muscle("biceps").build();
        RoutineExercise routineExercise = RoutineExercise.builder().id(1L).routine(routine).exercise(exercise).reps(1).sets(1).orderInRoutine(1).build();

        UpdateRoutineExerciseRequest req = new UpdateRoutineExerciseRequest(2,null,null);

        when(routineExerciseRepo.findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L, 1L)).thenReturn(Optional.of(routineExercise));

        RoutineExerciseDTO result = routineService.updateExercise(1L,1L, req);

        assertEquals(1L, result.ID());
        assertEquals(2, result.reps());
        assertEquals(1, result.sets());
        assertEquals(1, result.orderInRoutine());
        assertEquals("exercise1", result.exercise().name());
        assertEquals(1L, result.exercise().id());
        
        assertEquals(2, routineExercise.getReps());
        assertEquals(1, routineExercise.getSets());
        assertEquals(1, routineExercise.getOrderInRoutine());
        
        verify(routineExerciseRepo, times(1)).findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L,1L);
        verify(routineExerciseRepo, times(1)).save(routineExercise);
        verifyNoMoreInteractions(routineExerciseRepo);
    }

    @Test
    void updateExercise_ReturnsExerciseWithUpdatedSets_WhenOnlySetsAreSent(){
        Routine routine = createDefaultRoutine();
        Exercise exercise = Exercise.builder().id(1L).name("exercise1").description( "exercise for biceps").muscle("biceps").build();
        RoutineExercise routineExercise = RoutineExercise.builder().id(1L).routine(routine).exercise(exercise).reps(1).sets(1).orderInRoutine(1).build();

        UpdateRoutineExerciseRequest req = new UpdateRoutineExerciseRequest(null,2,null);

        when(routineExerciseRepo.findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L, 1L)).thenReturn(Optional.of(routineExercise));

        RoutineExerciseDTO result = routineService.updateExercise(1L,1L, req);

        assertEquals(1L, result.ID());
        assertEquals(1, result.reps());
        assertEquals(2, result.sets());
        assertEquals(1, result.orderInRoutine());
        assertEquals("exercise1", result.exercise().name());
        assertEquals(1L, result.exercise().id());

        assertEquals(1, routineExercise.getReps());
        assertEquals(2, routineExercise.getSets());
        assertEquals(1, routineExercise.getOrderInRoutine());

        verify(routineExerciseRepo, times(1)).findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L,1L);
        verify(routineExerciseRepo, times(1)).save(routineExercise);
        verifyNoMoreInteractions(routineExerciseRepo);
    }

    @Test
    void updateExercise_ReturnsExerciseWithUpdatedOrder_WhenOnlyOrderIsSent(){
        Routine routine = createDefaultRoutine();
        Exercise exercise = Exercise.builder().id(1L).name("exercise1").description( "exercise for biceps").muscle("biceps").build();
        RoutineExercise routineExercise = RoutineExercise.builder().id(1L).routine(routine).exercise(exercise).reps(1).sets(1).orderInRoutine(1).build();

        UpdateRoutineExerciseRequest req = new UpdateRoutineExerciseRequest(null,null,2);

        when(routineExerciseRepo.findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L, 1L)).thenReturn(Optional.of(routineExercise));

        RoutineExerciseDTO result = routineService.updateExercise(1L,1L, req);

        assertEquals(1L, result.ID());
        assertEquals(1, result.reps());
        assertEquals(1, result.sets());
        assertEquals(2, result.orderInRoutine());
        assertEquals("exercise1", result.exercise().name());
        assertEquals(1L, result.exercise().id());

        assertEquals(1, routineExercise.getReps());
        assertEquals(1, routineExercise.getSets());
        assertEquals(2, routineExercise.getOrderInRoutine());

        verify(routineExerciseRepo, times(1)).findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L,1L);
        verify(routineExerciseRepo, times(1)).save(routineExercise);
        verifyNoMoreInteractions(routineExerciseRepo);
    }

    @Test
    void updateExercise_DoesNotUpdate_WhenAllFieldAreNull(){
        Routine routine = createDefaultRoutine();
        Exercise exercise = Exercise.builder().id(1L).name("exercise1").description( "exercise for biceps").muscle("biceps").build();
        RoutineExercise routineExercise = RoutineExercise.builder().id(1L).routine(routine).exercise(exercise).reps(1).sets(1).orderInRoutine(1).build();

        UpdateRoutineExerciseRequest req = new UpdateRoutineExerciseRequest(null,null,null);

        when(routineExerciseRepo.findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L, 1L)).thenReturn(Optional.of(routineExercise));

        RoutineExerciseDTO result = routineService.updateExercise(1L,1L, req);

        assertEquals(1L, result.ID());
        assertEquals(1, result.reps());
        assertEquals(1, result.sets());
        assertEquals(1, result.orderInRoutine());
        assertEquals("exercise1", result.exercise().name());
        assertEquals(1L, result.exercise().id());

        assertEquals(1, routineExercise.getReps());
        assertEquals(1, routineExercise.getSets());
        assertEquals(1, routineExercise.getOrderInRoutine());

        verify(routineExerciseRepo, times(1)).findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L,1L);
        verify(routineExerciseRepo, times(1)).save(routineExercise);
        verifyNoMoreInteractions(routineExerciseRepo);
    }

    @Test
    void updateExercise_throwsResourceNotFoundException_WhenExerciseNotFoundInRoutine(){

        UpdateRoutineExerciseRequest req = new UpdateRoutineExerciseRequest(null,null,null);

        when(routineExerciseRepo.findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L, 1L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(
                        ResourceNotFoundException.class,
                        ()->routineService.updateExercise(1L,1L, req)
                );

        assertEquals("Exercise with id '1' not found or does not belong to routine 1", ex.getMessage());

        verify(routineExerciseRepo, times(1)).findByIdAndRoutineIdAndRoutineDeletedAtIsNull(1L,1L);
        verifyNoMoreInteractions(routineExerciseRepo);
    }


    @Test
    void removeExercise_removes_WhenExistsInRoutine(){
        when(routineExerciseRepo.deleteByIdIdAndRoutineId(1L,1L)).thenReturn(1);

        routineService.removeExercise(1L,1L);

        verify(routineExerciseRepo).deleteByIdIdAndRoutineId(1L,1L);
    }

    @Test
    void removeExercise_throwsResourceNotFoundException_WhenNotExistsInRoutine(){
        when(routineExerciseRepo.deleteByIdIdAndRoutineId(1L,1L)).thenReturn(0);

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                ()-> routineService.removeExercise(1L,1L)
        );

        assertEquals( "Exercise with id '1' not found or does not belong to routine 1", ex.getMessage());
        verifyNoMoreInteractions(routineExerciseRepo);
    }
}
