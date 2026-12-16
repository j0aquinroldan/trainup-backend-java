package com.joaquin_roldan.trainup_v2.controller;


import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class RoutineTrackingController {

    private final RoutineTrackingService routineTrackingService;

    @PostMapping("/routines/{routineId}")
    public ResponseEntity<RoutineTrackingDTO> followRoutine(@AuthenticationPrincipal User user, @PathVariable Long routineId ){
        return ResponseEntity.ok(routineTrackingService.create(user.getId(), routineId));
    }

    @DeleteMapping("/routines/{trackingId}")
    public ResponseEntity<Void> unFollowRoutine(@AuthenticationPrincipal User user, @PathVariable Long trackingId){
        routineTrackingService.remove(trackingId, user.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/routines")
    public ResponseEntity<List<RoutineTrackingDTO>> getRoutineTrackings(@AuthenticationPrincipal User user, @RequestParam(required = false) List<WorkoutStatus> statuses){
        return ResponseEntity.ok(routineTrackingService.getRoutinesByUser(user.getId(), statuses));
    }
}
