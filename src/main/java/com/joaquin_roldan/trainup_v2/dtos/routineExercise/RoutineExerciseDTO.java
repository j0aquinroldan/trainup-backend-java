package com.joaquin_roldan.trainup_v2.dtos.routineExercise;

import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;

public record RoutineExerciseDTO(
        Long id,
        ExerciseDTO exercise,
        int reps,
        int sets,
        int orderInRoutine
) {
}
