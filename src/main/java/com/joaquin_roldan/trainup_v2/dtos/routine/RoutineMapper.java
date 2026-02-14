package com.joaquin_roldan.trainup_v2.dtos.routine;

import com.joaquin_roldan.trainup_v2.dtos.routineExercise.RoutineExerciseMapper;
import com.joaquin_roldan.trainup_v2.model.Routine;

public class RoutineMapper {

    public static Routine fromDTO(RoutineRequest routineRequest) {
        return Routine.builder()
                .name(routineRequest.name())
                .description(routineRequest.description())
                .category(routineRequest.category())
                .difficulty(routineRequest.difficulty())
                .build();
    }

    public static RoutineDTO toDTO(Routine routine){
        return new RoutineDTO(
                routine.getId(),
                routine.getName(),
                routine.getDescription(),
                routine.getCategory(),
                routine.getDifficulty(),
                routine.getExercises()
                        .stream()
                        .map(RoutineExerciseMapper::toDTO)
                        .toList()
        );
    }

}
