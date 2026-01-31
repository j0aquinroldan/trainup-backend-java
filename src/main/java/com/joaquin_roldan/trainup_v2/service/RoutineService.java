package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.routine.CreateRoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.UpdateRoutineRequest;
import com.joaquin_roldan.trainup_v2.model.Difficulty;

import java.util.List;

public interface RoutineService {
    RoutineDTO create(CreateRoutineRequest routineRequest);

    List<RoutineDTO> getAll();

    RoutineDTO getByID(Long id);

    RoutineDTO update(Long id, UpdateRoutineRequest routineRequest);

    void delete(Long id);

    List<RoutineDTO> search(String name, Difficulty difficulty);
}
