package com.joaquin_roldan.trainup_v2.controller;


import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import com.joaquin_roldan.trainup_v2.service.RoutineTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class RoutineTrackingController {

    private final RoutineTrackingService routineTrackingService;

    @PostMapping("/{userId}/routines/{routineId}")
    public ResponseEntity<RoutineTrackingDTO> followRoutine(@PathVariable Long userId, @PathVariable Long routineId ){
        return ResponseEntity.ok(routineTrackingService.create(userId, routineId));
    }

    @DeleteMapping("/{userId}/routines/{trackingId}")
    public ResponseEntity<Void> unFollowRoutine(@PathVariable Long userId, @PathVariable Long trackingId){
        routineTrackingService.remove(trackingId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/routines")
    public ResponseEntity<List<RoutineTrackingDTO>> getRoutineTrackings(@PathVariable Long userId, @RequestParam(required = false) List<WorkoutStatus> statuses){
        return ResponseEntity.ok(routineTrackingService.getRoutinesByUser(userId, statuses));
    }
}
