package com.joaquin_roldan.trainup_v2.dtos.routine;

import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Routine;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoutineRequest(
        @NotBlank
        @Size(min = 2, max = 25)
        String name,

        @Size(max=200, message = "Description cannot exceed 200 characters")
        String description,

        @Size(max=200, message = "Description cannot exceed 60 characters")
        String category,
        Difficulty difficulty
) {
    public Routine toModel() {
        return new Routine(
                name, description, category, difficulty
        );
    }
}
