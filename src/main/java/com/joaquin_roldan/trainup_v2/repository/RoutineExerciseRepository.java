package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.RoutineExercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoutineExerciseRepository extends JpaRepository<RoutineExercise,Long> {

    Optional<RoutineExercise> findByIdAndRoutineId(Long id, Long routineId);

    boolean existsByIdAndRoutineId(Long id, Long routineId);
}
