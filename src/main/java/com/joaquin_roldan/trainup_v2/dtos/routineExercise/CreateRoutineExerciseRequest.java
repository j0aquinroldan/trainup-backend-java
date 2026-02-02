package com.joaquin_roldan.trainup_v2.dtos.routineExercise;

public record CreateRoutineExerciseRequest(
        Long exerciseID,
        int reps,
        int sets,
        int orderInRoutine
) {
}
