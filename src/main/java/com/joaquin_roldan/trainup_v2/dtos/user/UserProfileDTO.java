package com.joaquin_roldan.trainup_v2.dtos.user;

import com.joaquin_roldan.trainup_v2.dtos.routineTracking.SimpleRoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.model.Role;

import java.util.List;

public record UserProfileDTO(Long id,
                             String displayName,
                             String email,
                             Role role,
                             List<SimpleRoutineTrackingDTO> followedRoutines) {
}
