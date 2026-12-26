package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineMapper;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.CreateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.RoutineExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.RoutineExerciseMapper;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.UpdateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.exceptions.BadRequestException;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateFieldException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Exercise;
import com.joaquin_roldan.trainup_v2.model.Routine;
import com.joaquin_roldan.trainup_v2.model.RoutineExercise;
import com.joaquin_roldan.trainup_v2.repository.ExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineRepository;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoutineServiceImpl implements RoutineService {

    private final RoutineRepository routineRepo;
    private final ExerciseRepository exerciseRepo;
    private final RoutineExerciseRepository routineExerciseRepository;

    @Override
    @Transactional
    public RoutineDTO create(RoutineRequest routineRequest) {
        Routine routine = RoutineMapper.fromDTO(routineRequest);
        try {
            routine = routineRepo.saveAndFlush(routine);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateFieldException("Name", routineRequest.name());
        }
        return RoutineMapper.toDTO(routine);
    }

    @Override
    public List<RoutineDTO> getAll() { //implementar paginado despues
        return routineRepo.findAllByDeletedAtIsNull().stream().map(RoutineMapper::toDTO).toList();
    }

    @Override
    public boolean existsByName(String name) {
        return routineRepo.existsByName(name);
    }

    @Override
    public RoutineDTO getByID(Long id) {
        Routine routine = findEntityByID(id);
        return RoutineMapper.toDTO(routine);
    }

    @Override
    public Routine findEntityByID(Long id) {
        return routineRepo.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new ResourceNotFoundException("Routine not found with id: " + id));
    }

    @Override
    @Transactional
    public RoutineDTO update(Long id, RoutineRequest routineRequest) {
        Routine routine = findEntityByID(id);
        String name = routineRequest.name();
        if (name!=null && !name.equals(routine.getName())){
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
        try {
            routineRepo.saveAndFlush(routine);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateFieldException("Name", name);
        }
        return RoutineMapper.toDTO(routine);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Routine routine = findEntityByID(id);
        routine.setDeletedAt(Instant.now());
        routineRepo.save(routine);
    }

    @Override
    public List<RoutineDTO> search(String name, Difficulty difficulty) {
        return List.of();
    }

    @Override
    @Transactional
    public RoutineDTO addExercise(Long routineID, CreateRoutineExerciseRequest routineExerciseRequest) {
        Routine routine = findEntityByID(routineID);
        Exercise exercise = exerciseRepo.findByIdAndDeletedAtIsNull(routineExerciseRequest.exerciseID()).orElseThrow(
                ()-> new BadRequestException("Exercise with ID '" + routineExerciseRequest.exerciseID() + "' does not exist"));
        int sets = routineExerciseRequest.sets();
        int reps = routineExerciseRequest.reps();
        int order = routineExerciseRequest.orderInRoutine();

        RoutineExercise routineExercise= new RoutineExercise(routine,exercise,reps,sets,order);

        routine.addExercise(routineExercise);
        routineRepo.save(routine);
        return RoutineMapper.toDTO(routine);
    }

    @Override
    @Transactional
    public RoutineExerciseDTO updateExercise(Long routineID, Long routineExerciseID, UpdateRoutineExerciseRequest routineExerciseRequest) {
        RoutineExercise exercise = routineExerciseRepository.findByIdAndRoutineIdAndRoutineDeletedAtIsNull(routineExerciseID, routineID)
                .orElseThrow(
                        ()-> new ResourceNotFoundException("Exercise with id '" +routineExerciseID + "' not found or does not belong to routine " + routineID)
                );
        Integer sets =routineExerciseRequest.sets();
        Integer reps =routineExerciseRequest.reps();
        Integer order =routineExerciseRequest.orderInRoutine();

        if (sets != null) exercise.setSets(sets);
        if (reps != null) exercise.setReps(reps);
        if (order != null) exercise.setOrderInRoutine(order);

        routineExerciseRepository.save(exercise);
        return RoutineExerciseMapper.toDTO(exercise);
    }

    @Override
    @Transactional
    public void removeExercise(Long routineID, Long routineExerciseID) {
        int deleted = routineExerciseRepository.deleteByIdAndRoutineId(routineExerciseID, routineID);
        if (deleted ==0) throw new ResourceNotFoundException("Exercise with id '" +routineExerciseID + "' not found or does not belong to routine " + routineID);
    }
}
