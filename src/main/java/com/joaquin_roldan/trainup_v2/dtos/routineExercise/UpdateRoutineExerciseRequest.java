package com.joaquin_roldan.trainup_v2.dtos.routineExercise;

public record UpdateRoutineExerciseRequest(
        int sets,
        int reps,
        int orderInRoutine
) {
}
