package com.joaquin_roldan.trainup_v2.integration.repository;

import com.joaquin_roldan.trainup_v2.base.BaseContainerTest;
import com.joaquin_roldan.trainup_v2.model.*;
import com.joaquin_roldan.trainup_v2.repository.RoutineRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineTrackingRepository;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class RoutineTrackingRepositoryTest  extends BaseContainerTest {

    @Autowired
    RoutineTrackingRepository routineTrackingRepository;
    @Autowired
    UserRepository userRepo;
    @Autowired
    RoutineRepository routineRepo;

    private RoutineTracking savedRoutineTracking(){
        String fixtureName = RoutineTrackingRepositoryTest.class.getSimpleName();
        User user = userRepo.save(User.builder()
                .displayName(fixtureName)
                .email("routineTrackingRepositoryTest@test.com")
                .password("test")
                .build());
        Routine routine = routineRepo.save(Routine.builder()
                .name(fixtureName)
                .description("test")
                .category("test")
                .difficulty(Difficulty.EASY)
                .build());
        RoutineTracking routineTracking = RoutineTracking.builder().routine(routine).user(user).build();
        System.out.println(
                "Rutinas existentes: " + routineRepo.count()
        );
        RoutineTracking saved = routineTrackingRepository.save(routineTracking);
        System.out.println(
                "Transacción activa: " +
                        TransactionSynchronizationManager.isActualTransactionActive()
        );
        return saved;
    }

    @Test
    void deleteByIdAndUserId_returns0_whenNotExists(){
        int deleted = routineTrackingRepository.deleteByIdAndUserId(Long.MAX_VALUE, Long.MAX_VALUE);

        assertEquals(0, deleted);
    }

    @Test
    void deleteByIdAndUserId_returns1_whenExists(){
        RoutineTracking routine =savedRoutineTracking();
        int deleted = routineTrackingRepository.deleteByIdAndUserId(routine.getId(),routine.getUser().getId());

        assertEquals(1, deleted);
    }


    @Test
    void findRoutineTrackingsByUserIdAndStatusIn_returnsMatchingTrackings_whenStatusIsPending(){
        RoutineTracking routine =savedRoutineTracking();

        List<RoutineTracking> routines = routineTrackingRepository.findRoutineTrackingsByUserIdAndStatusIn(routine.getUser().getId(), List.of(WorkoutStatus.PENDING));
        assertFalse(routines.isEmpty());
    }

    @ParameterizedTest
    @EnumSource(value = WorkoutStatus.class, names = {"COMPLETED", "IN_PROGRESS"})
    void findRoutineTrackingsByUserIdAndStatusIn_returnsEmptyList_whenStatusIsCompletedOrInProgress(WorkoutStatus status){
        RoutineTracking routine =savedRoutineTracking();

        List<RoutineTracking> routines = routineTrackingRepository.findRoutineTrackingsByUserIdAndStatusIn(
                routine.getUser().getId(),
                List.of(status));
        assertTrue(routines.isEmpty());
    }

    @Test
    void findRoutineTrackingsByUserIdAndStatusIn_returnsEmptyList_whenStatusIsInProgress(){
        RoutineTracking routine =savedRoutineTracking();

        List<RoutineTracking> routines = routineTrackingRepository.findRoutineTrackingsByUserIdAndStatusIn(routine.getUser().getId(), List.of(WorkoutStatus.IN_PROGRESS));
        assertTrue(routines.isEmpty());
    }

    @Test
    void findRoutineTrackingsByUserId_returnsNonEmptyList_whenUserIdExists(){
        RoutineTracking routine =savedRoutineTracking();

        List<RoutineTracking> routines = routineTrackingRepository.findRoutineTrackingsByUserId(routine.getUser().getId());

        assertFalse(routines.isEmpty());
    }

    @Test
    void existsByUserIdAndRoutineId_returnsTrue_whenExists(){
        RoutineTracking routine =savedRoutineTracking();

        boolean exists=        routineTrackingRepository.existsByUserIdAndRoutineId(routine.getUser().getId(),routine.getRoutine().getId());
        assertTrue(exists);
    }
    @Test
    void existsByUserIdAndRoutineId_returnsFalse_whenRoutineIdDoesNotMatch(){
        RoutineTracking routine =savedRoutineTracking();
        boolean exists=        routineTrackingRepository.existsByUserIdAndRoutineId(routine.getUser().getId(), Long.MAX_VALUE);
        assertFalse(exists);
    }
    @Test
    void existsByUserIdAndRoutineId_returnsFalse_userIdDoesNotMatch(){
        RoutineTracking routine =savedRoutineTracking();
        boolean exists=        routineTrackingRepository.existsByUserIdAndRoutineId(Long.MAX_VALUE, routine.getRoutine().getId());
        assertFalse(exists);
    }

    @Autowired
    DataSource dataSource;

    @Test
    void showDatabase() throws SQLException {
        try (var connection = dataSource.getConnection()) {
            System.out.println("URL: " +
                    connection.getMetaData().getURL());

            System.out.println("Database: " +
                    connection.getCatalog());
        }
    }

}
