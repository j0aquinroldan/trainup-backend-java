package com.joaquin_roldan.trainup_v2.integration.repository;

import com.joaquin_roldan.trainup_v2.base.BaseContainerTest;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Exercise;
import com.joaquin_roldan.trainup_v2.model.Routine;
import com.joaquin_roldan.trainup_v2.model.RoutineExercise;
import com.joaquin_roldan.trainup_v2.repository.ExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
public class RoutineExerciseRepositoryTest extends BaseContainerTest{
    @Autowired
    RoutineExerciseRepository routineExerciseRepository;
    @Autowired
    RoutineRepository routineRepository;
    @Autowired
    ExerciseRepository exerciseRepository;

    private RoutineExercise savedRoutineExercise(){
        String fixtureName = RoutineExerciseRepositoryTest.class.getSimpleName();
        Exercise exercise = exerciseRepository.save(Exercise.builder().name(fixtureName).description("test").muscle("test").build());
        Routine routine = routineRepository.save(Routine.builder().name(fixtureName).description("test").category("test").difficulty(Difficulty.EASY).build());
        RoutineExercise routineExercise = RoutineExercise
                .builder().routine(routine).exercise(exercise).reps(1).sets(2).orderInRoutine(1).build();
        return routineExerciseRepository.save(routineExercise);
    }

   @Test
   void deleteByIdIdAndRoutineId_returns1_whenExists(){
       RoutineExercise routineExercise = savedRoutineExercise();
       int deleted = routineExerciseRepository.deleteByIdAndRoutineId(routineExercise.getId(),routineExercise.getRoutine().getId());
        assertEquals(1, deleted);
   }

   @Test
   void deleteByIdIdAndRoutineId_returns0_whenIdDoesNotMatch(){
       RoutineExercise routineExercise = savedRoutineExercise();
       int deleted = routineExerciseRepository.deleteByIdAndRoutineId(Long.MAX_VALUE,routineExercise.getRoutine().getId());
        assertEquals(0, deleted);
   }

   @Test
   void deleteByIdIdAndRoutineId_returns0_whenRoutineIdDoesNotMatch(){
       RoutineExercise routineExercise = savedRoutineExercise();
       int deleted = routineExerciseRepository.deleteByIdAndRoutineId(routineExercise.getId(),Long.MAX_VALUE);
        assertEquals(0, deleted);
   }
}
