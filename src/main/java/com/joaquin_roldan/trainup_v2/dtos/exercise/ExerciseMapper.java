package com.joaquin_roldan.trainup_v2.dtos.exercise;

import com.joaquin_roldan.trainup_v2.model.Exercise;
import org.springframework.web.util.HtmlUtils;

public class ExerciseMapper {

    public static ExerciseDTO toDTO(Exercise exercise){
        return new ExerciseDTO(
                exercise.getId(),
                HtmlUtils.htmlEscape(exercise.getName()),
                HtmlUtils.htmlEscape(exercise.getDescription()),
                HtmlUtils.htmlEscape(exercise.getMuscle()));
    }

    public static Exercise fromDTO(ExerciseRequest request){
        return Exercise.builder()
                .name(request.name())
                .description(request.description())
                .muscle(request.muscle())
                .build();
    }
}
