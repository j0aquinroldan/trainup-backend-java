package com.joaquin_roldan.trainup_v2.dtos.exercise;

import com.joaquin_roldan.trainup_v2.model.Exercise;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record ExerciseRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
        String name,
        @Size(max=200, message = "Description cannot exceed 200 characters")
        String description,
        @Size(max = 500, message = "Muscle must be between 3 and 100 characters")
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
