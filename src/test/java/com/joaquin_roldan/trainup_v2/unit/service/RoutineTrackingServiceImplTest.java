package com.joaquin_roldan.trainup_v2.unit.service;

import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateElementException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.*;
import com.joaquin_roldan.trainup_v2.repository.RoutineTrackingRepository;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import com.joaquin_roldan.trainup_v2.service.impl.RoutineTrackingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoutineTrackingServiceImplTest {

    @Mock
    private RoutineTrackingRepository routineTrackingRepository;
    @Mock
    private UserService userService;
    @Mock
    private RoutineService routineService;

    @InjectMocks
    private RoutineTrackingServiceImpl routineTrackingService;

    @Test
    void create_throwsException_whenUserNotExists(){
        when(userService.findEntityByID(1L)).thenThrow(ResourceNotFoundException.class);

        assertThrows(ResourceNotFoundException.class, ()-> routineTrackingService.create(1L,2L));
    }

    @Test
    void create_throwsException_whenRoutineNotExists(){
        when(userService.findEntityByID(1L)).thenReturn(mock(User.class));
        when(routineService.findEntityByID(2L)).thenThrow(ResourceNotFoundException.class);

        assertThrows(ResourceNotFoundException.class, ()-> routineTrackingService.create(1L,2L));
    }


    @Test
    void create_returnsDTO_whenUserAndRoutineExistAndTrackingDoesNotExist(){
        Routine routine = Routine.builder().id(2L).name("rut").description("desc").category("cat").build();
        User user = User.builder().id(1L).displayName("test").build();
        when(userService.findEntityByID(1L)).thenReturn(user);
        when(routineService.findEntityByID(2L)).thenReturn(routine);
        when(routineTrackingRepository.existsByUserIdAndRoutineId(1L,2L)).thenReturn(false);
        when(routineTrackingRepository.save(any())).thenAnswer(
                invocation->{
                    RoutineTracking rt = invocation.getArgument(0);
                    ReflectionTestUtils.setField(rt, "id", 3L);
                    return rt;
                }
        );

        RoutineTrackingDTO result = routineTrackingService.create(1L,2L);

        assertEquals(routine.getId(), result.routine().id());
        assertEquals(routine.getName(), result.routine().name());
        verify(routineTrackingRepository, times(1)).save(any(RoutineTracking.class));
        verify(userService, times(1)).findEntityByID(1L);
        verify(routineService, times(1)).findEntityByID(2L);
        verify(routineTrackingRepository, times(1)).existsByUserIdAndRoutineId(1L, 2L);
    }

    @Test
    void create_throwsDuplicateElementException_whenTrackingAlreadyExists(){
        when(routineTrackingRepository.existsByUserIdAndRoutineId(1L,2L)).thenReturn(true);

        DuplicateElementException ex = assertThrows(DuplicateElementException.class,
                ()->routineTrackingService.create(1L,2L));
        assertEquals("User already follows routine 2",ex.getMessage());
    }

    @Test
    void remove_throwsResourceNotFoundException_whenNotExists(){
        when(routineTrackingRepository.deleteByIdAndUserId(1L,1L)).thenReturn(0);

        assertThrows(ResourceNotFoundException.class, ()-> routineTrackingService.remove(1L,1L));
        verify(routineTrackingRepository,times(1)).deleteByIdAndUserId(1L,1L);
    }

    @Test
    void remove_removes_whenIdAndUserAreValid(){
        when(routineTrackingRepository.deleteByIdAndUserId(1L,1L)).thenReturn(1);

        assertDoesNotThrow(()-> routineTrackingService.remove(1L,1L));
        verify(routineTrackingRepository,times(1)).deleteByIdAndUserId(1L,1L);
    }

    @Test
    void updateStatus_updatesStatusAndSaves_whenTrackingIsProvided(){
        RoutineTracking routineTracking = mock(RoutineTracking.class);

        routineTrackingService.updateStatus(routineTracking);

        verify(routineTracking, times(1)).updateStatus();
        verify(routineTrackingRepository, times(1)).save(routineTracking);
    }

    @Test
    void getRoutinesByUser_returnsAll_whenStatusesAreNull(){
        routineTrackingService.getRoutinesByUser(1L, null);

        verify(routineTrackingRepository, times(1)).findRoutineTrackingsByUserId(1L);
        verify(routineTrackingRepository, never()).findRoutineTrackingsByUserIdAndStatusIn(eq(1L),any());
    }

    @Test
    void getRoutinesByUser_returnsAll_whenStatusesAreEmpty(){
        routineTrackingService.getRoutinesByUser(1L, List.of());

        verify(routineTrackingRepository, times(1)).findRoutineTrackingsByUserId(1L);
        verify(routineTrackingRepository, never()).findRoutineTrackingsByUserIdAndStatusIn(eq(1L),any());
    }

    @Test
    void getRoutinesByUser_returnsOnlyCompleted_whenStatusIsProvided(){
        routineTrackingService.getRoutinesByUser(1L, List.of(WorkoutStatus.COMPLETED));

        verify(routineTrackingRepository, never()).findRoutineTrackingsByUserId(1L);
        verify(routineTrackingRepository, times(1)).findRoutineTrackingsByUserIdAndStatusIn(eq(1L),any());
    }
}
