package com.joaquin_roldan.trainup_v2.dtos.exercise;

import com.joaquin_roldan.trainup_v2.model.Exercise;

public class ExerciseMapper {

    public static ExerciseDTO toDTO(Exercise exercise){
        return new ExerciseDTO(
                exercise.getId(),
                exercise.getName(),
                exercise.getDescription(),
                exercise.getMuscle());
    }

    public static Exercise fromDTO(ExerciseRequest request){
        return Exercise.builder()
                .name(request.name())
                .description(request.description())
                .muscle(request.muscle())
                .build();
    }
}
