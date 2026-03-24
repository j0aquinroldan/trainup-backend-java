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
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RoutineExerciseRepositoryTest extends BaseContainerTest{
    @Autowired
    RoutineExerciseRepository routineExerciseRepository;
    @Autowired
    RoutineRepository routineRepository;
    @Autowired
    ExerciseRepository exerciseRepository;

    private RoutineExercise savedRoutineExercise(){
        Exercise exercise = exerciseRepository.save(Exercise.builder().name("test").description("test").muscle("test").build());
        Routine routine = routineRepository.save(Routine.builder().name("test").description("test").category("test").difficulty(Difficulty.EASY).build());
        RoutineExercise routineExercise = RoutineExercise
                .builder().routine(routine).exercise(exercise).reps(1).sets(2).orderInRoutine(1).build();
        return routineExerciseRepository.save(routineExercise);
    }
    @Test
   void findByIdAndRoutineId_returnsRoutine_whenExists(){
        RoutineExercise routineExercise = savedRoutineExercise();
       routineExerciseRepository.findByIdAndRoutineId(routineExercise.getId(),routineExercise.getRoutine().getId());
   }

   @Test
   void findByIdAndRoutineId_returnsEmpty_whenIdDoesNotMatch(){
       RoutineExercise routineExercise = savedRoutineExercise();
       routineExerciseRepository.findByIdAndRoutineId(routineExercise.getId(),1L);
   }

   @Test
   void findByIdAndRoutineId_returnsEmpty_whenRoutineIdDoesNotMatch(){
       RoutineExercise routineExercise = savedRoutineExercise();
       routineExerciseRepository.findByIdAndRoutineId(1L,routineExercise.getRoutine().getId());
   }

   @Test
   void deleteByIdIdAndRoutineId_returns1_whenExists(){
       RoutineExercise routineExercise = savedRoutineExercise();
       int deleted = routineExerciseRepository.deleteByIdIdAndRoutineId(routineExercise.getId(),routineExercise.getRoutine().getId());
        assertEquals(1, deleted);
   }

   @Test
   void deleteByIdIdAndRoutineId_returns0_whenIdDoesNotMatch(){
       RoutineExercise routineExercise = savedRoutineExercise();
       int deleted = routineExerciseRepository.deleteByIdIdAndRoutineId(1L,routineExercise.getRoutine().getId());
        assertEquals(0, deleted);
   }

   @Test
   void deleteByIdIdAndRoutineId_returns0_whenRoutineIdDoesNotMatch(){
       RoutineExercise routineExercise = savedRoutineExercise();
       int deleted = routineExerciseRepository.deleteByIdIdAndRoutineId(routineExercise.getId(),1L);
        assertEquals(0, deleted);
   }
}
