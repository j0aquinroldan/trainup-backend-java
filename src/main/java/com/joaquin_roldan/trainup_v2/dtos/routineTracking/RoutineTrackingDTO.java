package com.joaquin_roldan.trainup_v2.dtos.routineTracking;

import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;

import java.time.LocalDateTime;

public record RoutineTrackingDTO(
        Long id,
        RoutineDTO routine,
        LocalDateTime startDate,
        LocalDateTime completionDate,
        WorkoutStatus status
) {
}
