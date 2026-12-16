package com.joaquin_roldan.trainup_v2.controller;


import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.CreateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.RoutineExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.UpdateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/routines")
@RequiredArgsConstructor
public class RoutineController {

    private final RoutineService routineService;

    @SuppressWarnings("JvmTaintAnalysis")
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<RoutineDTO> create(@Valid @RequestBody RoutineRequest routineRequest){
        RoutineDTO routine = routineService.create(routineRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(routine);
    }

    @GetMapping
    public ResponseEntity< List<RoutineDTO>> getAll(){
        List<RoutineDTO> routines = routineService.getAll();
        return ResponseEntity.ok(routines);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoutineDTO> getByID(@PathVariable Long id){
        RoutineDTO routine = (routineService.getByID(id));
        return ResponseEntity.ok(routine);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<RoutineDTO> update(@PathVariable Long id, @Valid @RequestBody RoutineRequest routineRequest){
        RoutineDTO updatedRoutine = routineService.update(id, routineRequest);
        return ResponseEntity.ok(updatedRoutine);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Archive a routine, preserving existing user trackings")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        routineService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @SuppressWarnings("JvmTaintAnalysis")
    @PostMapping("/{id}/exercises")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<RoutineDTO> addExercise(@PathVariable Long id, @Valid @RequestBody CreateRoutineExerciseRequest routineExerciseRequest){
        RoutineDTO routine = routineService.addExercise(id, routineExerciseRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(routine);
    }

    @PatchMapping("/{id}/exercises/{exerciseID}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<RoutineExerciseDTO> updateExercise(@PathVariable Long id, @PathVariable Long exerciseID, @Valid @RequestBody UpdateRoutineExerciseRequest routineExerciseRequest){
        RoutineExerciseDTO exercise = routineService.updateExercise(id, exerciseID, routineExerciseRequest);
        return ResponseEntity.ok(exercise);
    }

    @DeleteMapping("/{id}/exercises/{exerciseID}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> removeExercise(@PathVariable Long id, @Valid @PathVariable Long exerciseID){
        routineService.removeExercise(id, exerciseID);
        return ResponseEntity.noContent().build();
    }
}
