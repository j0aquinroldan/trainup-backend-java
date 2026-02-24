package com.joaquin_roldan.trainup_v2.service;

import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.model.RoutineTracking;

public interface RoutineTrackingService {

    RoutineTrackingDTO create(Long UserID, Long RoutineID);
    void remove(Long ID, Long userID);

    void updateStatus(RoutineTracking routineTracking);
}
