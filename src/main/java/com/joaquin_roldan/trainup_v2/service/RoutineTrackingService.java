package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.model.RoutineTracking;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import java.util.List;

public interface RoutineTrackingService {

    RoutineTrackingDTO create(Long UserID, Long RoutineID);
    void remove(Long ID, Long userID);

    void updateStatus(RoutineTracking routineTracking);

    List<RoutineTrackingDTO> getRoutinesByUser(Long userId, List<WorkoutStatus> statuses);
}
