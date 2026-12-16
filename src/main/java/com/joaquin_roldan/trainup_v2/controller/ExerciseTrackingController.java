package com.joaquin_roldan.trainup_v2.controller;


import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.service.ExerciseTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/exercise-trackings")
@RequiredArgsConstructor
public class ExerciseTrackingController {

    private final ExerciseTrackingService exerciseTrackingService;

    @PatchMapping("/{id}/complete")
    public ResponseEntity<Void> completeExercise(@PathVariable Long id, @AuthenticationPrincipal User user){
        exerciseTrackingService.complete(id, user.getId());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/uncomplete")
    public ResponseEntity<Void> uncompleteExercise(@PathVariable Long id, @AuthenticationPrincipal User user){
        exerciseTrackingService.uncomplete(id, user.getId());
        return ResponseEntity.ok().build();
    }
}
