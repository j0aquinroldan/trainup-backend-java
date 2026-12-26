package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.CreateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.RoutineExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.UpdateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Routine;

import java.util.List;

public interface RoutineService {
    RoutineDTO create(RoutineRequest routineRequest);

    List<RoutineDTO> getAll();

    boolean existsByName(String name);

    RoutineDTO getByID(Long id);

    Routine findEntityByID(Long id);

    RoutineDTO update(Long id, RoutineRequest routineRequest);

    void delete(Long id);

    List<RoutineDTO> search(String name, Difficulty difficulty);

    RoutineDTO addExercise(Long routineID, CreateRoutineExerciseRequest routineExercise);

    RoutineExerciseDTO updateExercise(Long routineID, Long exerciseID, UpdateRoutineExerciseRequest routineExerciseRequest);

    void removeExercise(Long id, Long exerciseID);
}
