package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseMapper;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateFieldException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.Exercise;
import com.joaquin_roldan.trainup_v2.repository.ExerciseRepository;
import com.joaquin_roldan.trainup_v2.service.ExerciseService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExerciseServiceImpl implements ExerciseService {

    private final ExerciseRepository exerciseRepo;

    @Override
    @Transactional
    public ExerciseDTO create(ExerciseRequest exerciseRequest) {
        Exercise exercise = ExerciseMapper.fromDTO(exerciseRequest);
        try {
            exercise = exerciseRepo.saveAndFlush(exercise);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateFieldException("Name", exerciseRequest.name());
        }
        return ExerciseMapper.toDTO(exercise);
    }

    @Override
    public ExerciseDTO getByID(Long id) {
        Exercise exercise = findByID(id);
        return ExerciseMapper.toDTO(exercise);
    }

    private Exercise findByID(Long id){
        return exerciseRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("Exercise not found with id: " + id));
    }

    @Override
    public List<ExerciseDTO> getAll() {
        return exerciseRepo.findAll().stream().map(ExerciseMapper::toDTO).toList();
    }

    @Override
    @Transactional
    public ExerciseDTO update(Long id, ExerciseRequest exerciseRequest) {
        Exercise exercise = findByID(id);
        String name = exerciseRequest.name();
        String description = exerciseRequest.description();
        String muscle = exerciseRequest.muscle();

        if (name!=null && !name.equals(exercise.getName())){
            exercise.setName(name);
        }
        if (description!=null){
            exercise.setDescription(description);
        }
        if (muscle!=null){
            exercise.setMuscle(muscle);
        }

        try {
            exercise = exerciseRepo.saveAndFlush(exercise);
        } catch (Exception e) {
            throw new DuplicateFieldException("Name", exerciseRequest.name());
        }

        return ExerciseMapper.toDTO(exercise);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!exerciseRepo.existsById(id)) throw new ResourceNotFoundException("Exercise not found with id: " + id);
        exerciseRepo.deleteById(id);
    }
}
