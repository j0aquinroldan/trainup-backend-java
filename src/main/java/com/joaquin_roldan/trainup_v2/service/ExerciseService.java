package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;

import java.util.List;

public interface ExerciseService {
    ExerciseDTO create(ExerciseRequest exerciseRequest);

    ExerciseDTO getByID(Long id);

    List<ExerciseDTO> getAll();

    boolean existsByName(String name);

    ExerciseDTO update(Long id, ExerciseRequest exerciseRequest);

    void delete(Long id);
}
