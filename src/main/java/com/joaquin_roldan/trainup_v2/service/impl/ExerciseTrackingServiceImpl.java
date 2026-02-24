package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.ExerciseTracking;
import com.joaquin_roldan.trainup_v2.repository.ExerciseTrackingRepository;
import com.joaquin_roldan.trainup_v2.service.ExerciseTrackingService;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExerciseTrackingServiceImpl implements ExerciseTrackingService {

    private final ExerciseTrackingRepository exerciseTrackingRepository;
    private final RoutineTrackingService routineTrackingService;

    @Override
    @Transactional
    public void complete(Long id) {
        ExerciseTracking exerciseTracking = getExerciseTracking(id);
        exerciseTracking.setCompleted(true);
        routineTrackingService.updateStatus(exerciseTracking.getRoutineTracking());
    }

    @Override
    @Transactional
    public void uncomplete(Long id) {
        ExerciseTracking exerciseTracking = getExerciseTracking(id);
        exerciseTracking.setCompleted(false);
        routineTrackingService.updateStatus(exerciseTracking.getRoutineTracking());
    }

    private ExerciseTracking getExerciseTracking(Long id) {
        return exerciseTrackingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise tracking with id '" + id + "' not found"));
    }

}
