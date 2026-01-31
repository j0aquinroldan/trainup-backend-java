package com.joaquin_roldan.trainup_v2.dtos.exercise;

import com.joaquin_roldan.trainup_v2.model.Exercise;

public record ExerciseRequest(
        String name,
        String description,
        String muscle
) {
    public Exercise toModel() {
        return new Exercise(
                name,
                description,
                muscle
        );
    }
}
