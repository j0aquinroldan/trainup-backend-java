package com.joaquin_roldan.trainup_v2.dtos.routineTracking;

import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineMapper;
import com.joaquin_roldan.trainup_v2.model.RoutineTracking;

public class RoutineTrackingMapper {

    public static RoutineTrackingDTO toDTO(RoutineTracking routineTracking){
        return new RoutineTrackingDTO(
                routineTracking.getId(),
                RoutineMapper.toDTO(routineTracking.getRoutine()),
                routineTracking.getStartDate(),
                routineTracking.getCompletionDate(),
                routineTracking.getStatus()
        );
    }

    public static SimpleRoutineTrackingDTO toSimpleRoutineTrackingDTO(RoutineTracking routineTracking) {
        return new SimpleRoutineTrackingDTO(
                routineTracking.getId(),
                RoutineMapper.toSimpleRoutineDTO(routineTracking.getRoutine()),
                routineTracking.getStatus()
        );
    }
}
