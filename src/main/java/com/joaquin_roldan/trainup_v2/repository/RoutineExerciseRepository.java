package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.RoutineExercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RoutineExerciseRepository extends JpaRepository<RoutineExercise,Long> {

    Optional<RoutineExercise> findByIdAndRoutineIdAndRoutineDeletedAtIsNull(Long id, Long routineId);

    boolean existsByExerciseIdAndRoutineDeletedAtIsNull(Long exerciseId);

    @Modifying
    @Query("DELETE FROM RoutineExercise re WHERE re.id= :id AND re.routine.id = :routineId " +
            "AND re.routine.id IN (SELECT r.id FROM Routine r WHERE r.deletedAt IS NULL)")
    int deleteByIdIdAndRoutineId(Long id, Long routineId);

}
