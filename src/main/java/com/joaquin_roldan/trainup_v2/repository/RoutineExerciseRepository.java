package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.RoutineExercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RoutineExerciseRepository extends JpaRepository<RoutineExercise,Long> {

    Optional<RoutineExercise> findByIdAndRoutineId(Long id, Long routineId);

    @Modifying
    @Query("DELETE FROM RoutineExercise re WHERE re.id= :id AND re.routine.id = :routineId")
    int deleteByIdIdAndRoutineId(Long id, Long routineId);

}
