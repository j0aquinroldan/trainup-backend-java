package com.joaquin_roldan.trainup_v2.dtos.exercise;

import com.joaquin_roldan.trainup_v2.model.Exercise;

public record ExerciseDTO(
         Long id,
         String name,
         String description,
         String muscle
) {
    public static ExerciseDTO from(Exercise exercise) {
        return new ExerciseDTO(
                exercise.getId(),
                exercise.getName(),
                exercise.getDescription(),
                exercise.getMuscle());
    }
}
