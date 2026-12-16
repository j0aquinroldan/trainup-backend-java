package com.joaquin_roldan.trainup_v2.controller;

import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;
import com.joaquin_roldan.trainup_v2.service.ExerciseService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exercises")
@RequiredArgsConstructor
public class ExerciseController {

    private final ExerciseService exerciseService;

    @SuppressWarnings("JvmTaintAnalysis")
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ExerciseDTO> create(@Valid  @RequestBody ExerciseRequest exerciseRequest){
        ExerciseDTO exerciseDTO = exerciseService.create(exerciseRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(exerciseDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExerciseDTO> getByID(@PathVariable Long id){
        ExerciseDTO exerciseDTO = exerciseService.getByID(id);
        return ResponseEntity.ok(exerciseDTO);
    }

    @GetMapping
    public ResponseEntity<List<ExerciseDTO>> getAll(){
        List<ExerciseDTO> exercises = exerciseService.getAll();
        return ResponseEntity.ok(exercises);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ExerciseDTO> update(@PathVariable Long id, @Valid @RequestBody ExerciseRequest exerciseRequest){
        ExerciseDTO exerciseDTO = exerciseService.update(id, exerciseRequest);
        return ResponseEntity.ok(exerciseDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Archive an exercise (409 if used by an active routine)")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        exerciseService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
