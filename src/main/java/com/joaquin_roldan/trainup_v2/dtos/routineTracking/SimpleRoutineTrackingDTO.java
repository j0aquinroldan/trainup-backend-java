package com.joaquin_roldan.trainup_v2.dtos.routineTracking;

import com.joaquin_roldan.trainup_v2.dtos.routine.SimpleRoutineDTO;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;

public record SimpleRoutineTrackingDTO(Long id,
                                       SimpleRoutineDTO routine,
                                       WorkoutStatus status) {
}
