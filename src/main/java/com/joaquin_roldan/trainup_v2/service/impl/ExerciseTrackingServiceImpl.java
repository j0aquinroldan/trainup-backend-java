package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.ExerciseTracking;
import com.joaquin_roldan.trainup_v2.repository.ExerciseTrackingRepository;
import com.joaquin_roldan.trainup_v2.service.ExerciseTrackingService;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciseTrackingServiceImpl implements ExerciseTrackingService {

    private final ExerciseTrackingRepository exerciseTrackingRepository;
    private final RoutineTrackingService routineTrackingService;

    @Override
    @Transactional
    public void complete(Long id, Long userId) {
        ExerciseTracking exerciseTracking = getExerciseTracking(id);
        if (!exerciseTracking.getRoutineTracking().getUser().getId().equals(userId)) {
            throw new AccessDeniedException("User does not have permission to complete this exercise");
        }
        exerciseTracking.setCompleted(true);
        routineTrackingService.updateStatus(exerciseTracking.getRoutineTracking());
    }

    @Override
    @Transactional
    public void completeRoutine(Long routineTrackingId, Long userId) {
        List<ExerciseTracking> exerciseTrackings =
                exerciseTrackingRepository.findAllByRoutineTracking_Id(routineTrackingId);
        if (exerciseTrackings.isEmpty()) {
            throw new ResourceNotFoundException("No exercise trackings found for routine tracking " + routineTrackingId);
        }
        if (!exerciseTrackings.get(0).getRoutineTracking().getUser().getId().equals(userId)) {
            throw new AccessDeniedException("User does not have permission to complete this routine");
        }

        exerciseTrackings.forEach(exerciseTracking -> exerciseTracking.setCompleted(true));
        routineTrackingService.updateStatus(exerciseTrackings.get(0).getRoutineTracking());
    }

    @Override
    @Transactional
    public void uncomplete(Long id, Long userId) {
        ExerciseTracking exerciseTracking = getExerciseTracking(id);
        if (!exerciseTracking.getRoutineTracking().getUser().getId().equals(userId)) {
            throw new AccessDeniedException("User does not have permission to uncomplete this exercise");
        }
        exerciseTracking.setCompleted(false);
        routineTrackingService.updateStatus(exerciseTracking.getRoutineTracking());
    }

    private ExerciseTracking getExerciseTracking(Long id) {
        return exerciseTrackingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise tracking not found with id " + id));
    }

}
