package com.joaquin_roldan.trainup_v2.dtos.routine;

import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Routine;

public record RoutineDTO(
        String name,
        String description,
        String category,
        Difficulty difficulty
) {
    public static RoutineDTO from(Routine routine) {
        return new RoutineDTO(
                routine.getName(),
                routine.getDescription(),
                routine.getCategory(),
                routine.getDifficulty()
        );
    }
}
