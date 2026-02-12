package com.joaquin_roldan.trainup_v2.dtos.routineExercise;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UpdateRoutineExerciseRequest(

        @Min(value = 1, message = "Min 1 reps")
        @Max(value = 10, message = "Max 100 reps")
        Integer reps,

        @Min(value = 1, message = "Min 1 set")
        @Max(value = 10, message = "Max 10 sets")
        Integer sets,

        @Min(value = 1, message = "Order must be greater than 0")
        @Max(value = 10, message = "Order must be lesser than 20")
        Integer orderInRoutine
) {
}
