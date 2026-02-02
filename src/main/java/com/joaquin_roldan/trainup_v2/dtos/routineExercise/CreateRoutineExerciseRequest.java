package com.joaquin_roldan.trainup_v2.dtos.routineExercise;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateRoutineExerciseRequest(
        @NotNull(message = "Exercise id is required")
        Long exerciseID,

        @NotNull(message = "Reps are required")
        @Min(value = 1, message = "Min 1 reps")
        @Max(value = 10, message = "Max 100 reps")
        int reps,

        @NotNull(message = "Sets are required")
        @Min(value = 1, message = "Min 1 set")
        @Max(value = 10, message = "Max 10 sets")
        int sets,

        @NotNull(message = "Order is required")
        @Min(value = 1, message = "Order must be greater than 0")
        @Max(value = 10, message = "Order must be lesser than 20")
        int orderInRoutine
) {
}
