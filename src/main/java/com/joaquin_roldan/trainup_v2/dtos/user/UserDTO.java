package com.joaquin_roldan.trainup_v2.dtos.user;

import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.model.Role;
import java.util.List;

public record UserDTO(
        Long id,
        String displayName,
        String email,
        Role role,
        List<RoutineTrackingDTO> followedRoutines
) {}
