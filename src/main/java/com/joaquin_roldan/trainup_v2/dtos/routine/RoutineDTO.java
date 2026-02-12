package com.joaquin_roldan.trainup_v2.dtos.routine;

import com.joaquin_roldan.trainup_v2.dtos.routineExercise.RoutineExerciseDTO;
import com.joaquin_roldan.trainup_v2.model.Difficulty;

import java.util.List;

public record RoutineDTO(
        Long id,
        String name,
        String description,
        String category,
        Difficulty difficulty,
        List<RoutineExerciseDTO> exercises
) {}
