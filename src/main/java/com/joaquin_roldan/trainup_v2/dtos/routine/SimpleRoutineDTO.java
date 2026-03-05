package com.joaquin_roldan.trainup_v2.dtos.routine;

import com.joaquin_roldan.trainup_v2.model.Difficulty;

public record SimpleRoutineDTO(Long id,
                               String name,
                               String category,
                               Difficulty difficulty) {
}
