package com.joaquin_roldan.trainup_v2.dtos.routine;

import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Routine;

public record CreateRoutineRequest(
        String name,
        String decription,
        String category,
        Difficulty difficulty
) {
    public Routine toModel() {
        return new Routine(
                name, decription, category, difficulty
        );
    }
}
