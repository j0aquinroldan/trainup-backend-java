package com.joaquin_roldan.trainup_v2.dtos.routineExercise;

import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseMapper;
import com.joaquin_roldan.trainup_v2.model.RoutineExercise;

public class RoutineExerciseMapper {

    public static RoutineExerciseDTO toDTO(RoutineExercise routineExercise){
        return new RoutineExerciseDTO(
                routineExercise.getId(),
                ExerciseMapper.toDTO(routineExercise.getExercise()),
                routineExercise.getReps(),
                routineExercise.getSets(),
                routineExercise.getOrderInRoutine());
    }
}
