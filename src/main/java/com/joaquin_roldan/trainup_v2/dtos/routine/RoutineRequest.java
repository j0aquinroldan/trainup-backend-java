package com.joaquin_roldan.trainup_v2.dtos.routine;

import com.joaquin_roldan.trainup_v2.model.Difficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record RoutineRequest(
        @NotBlank
        @Size(min = 2, max = 25)
        String name,

        @NotBlank
        @Size(max=200, message = "Description cannot exceed 200 characters")
        String description,

        @NotBlank
        @Size(max=200, message = "Description cannot exceed 60 characters")
        String category,
        Difficulty difficulty
) {}
