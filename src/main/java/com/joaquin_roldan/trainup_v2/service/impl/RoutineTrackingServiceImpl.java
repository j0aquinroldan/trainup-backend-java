package com.joaquin_roldan.trainup_v2.service.impl;

import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingMapper;
import com.joaquin_roldan.trainup_v2.exceptions.DuplicateElementException;
import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import com.joaquin_roldan.trainup_v2.model.Routine;
import com.joaquin_roldan.trainup_v2.model.RoutineTracking;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import com.joaquin_roldan.trainup_v2.repository.RoutineTrackingRepository;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import com.joaquin_roldan.trainup_v2.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class RoutineTrackingServiceImpl implements RoutineTrackingService {

    private final RoutineTrackingRepository routineTrackingRepository;
    private final RoutineService routineService;
    private final UserService userService;

    @Override
    public RoutineTrackingDTO create(Long userID, Long routineID) {
        if (routineTrackingRepository.existsByUserIdAndRoutineId(userID, routineID)){
            throw new DuplicateElementException("User already follows routine " + routineID);
        }
        User user = userService.findEntityByID(userID);
        Routine routine = routineService.findEntityByID(routineID);

        RoutineTracking routineTracking = new RoutineTracking(routine, user);

        RoutineTracking saved = routineTrackingRepository.save(routineTracking);
        return RoutineTrackingMapper.toDTO(saved);
    }

    @Override
    public void remove(Long id, Long userID) {
        int deleted = routineTrackingRepository.deleteByIdAndUserId(id, userID);
        if (deleted == 0) {
            if (routineTrackingRepository.existsById(id)) {
                throw new AccessDeniedException("User does not have permission to unfollow this routine");
            }
            throw new ResourceNotFoundException("Routine with id '" +id  + "' not found or is not followed by user " + userID);
        }
    }

    @Override
    public void updateStatus(RoutineTracking routineTracking) {
        routineTracking.updateStatus();
        routineTrackingRepository.save(routineTracking);
    }

    @Override
    public List<RoutineTrackingDTO> getRoutinesByUser(Long userId, List<WorkoutStatus> statuses) {
        if (statuses == null || statuses.isEmpty())
            return routineTrackingRepository.findRoutineTrackingsByUserId(userId).stream().map(RoutineTrackingMapper::toDTO).toList();
        return routineTrackingRepository.findRoutineTrackingsByUserIdAndStatusIn(userId, statuses).stream().map(RoutineTrackingMapper::toDTO).toList();
    }
}
