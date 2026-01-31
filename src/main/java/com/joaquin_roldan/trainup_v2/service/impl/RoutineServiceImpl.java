package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.dtos.routine.CreateRoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.UpdateRoutineRequest;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Routine;
import com.joaquin_roldan.trainup_v2.repository.RoutineRepository;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoutineServiceImpl implements RoutineService {

    private final RoutineRepository routineRepo;

    @Override
    @Transactional
    public RoutineDTO create(CreateRoutineRequest routineRequest) {
        Routine routine = routineRepo.save(routineRequest.toModel());
        return RoutineDTO.from(routine);
    }

    @Override
    public List<RoutineDTO> getAll() { //implementar paginado despues
        return routineRepo.findAll().stream().map(RoutineDTO::from).toList();
    }

    @Override
    public RoutineDTO getByID(Long id) {
        Routine routine = findById(id);
        return RoutineDTO.from(routine);
    }

    private Routine findById(Long id) {
        return routineRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Routine not found with id: " + id));
    }

    @Override
    @Transactional
    public RoutineDTO update(Long id, UpdateRoutineRequest routineRequest) {
        Routine routine = findById(id);
        if (routineRequest.name()!=null ){
            routine.setName(routineRequest.name());
        }
        if (routineRequest.description()!=null ){
            routine.setDescription(routineRequest.description());
        }
        if (routineRequest.category()!=null ){
            routine.setCategory(routineRequest.category());
        }
        if (routineRequest.difficulty()!=null ){
            routine.setDifficulty(routineRequest.difficulty());
        }
        return RoutineDTO.from(routineRepo.save(routine));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        routineRepo.deleteById(id);
    }

    @Override
    public List<RoutineDTO> search(String name, Difficulty difficulty) {
        return List.of();
    }


}
