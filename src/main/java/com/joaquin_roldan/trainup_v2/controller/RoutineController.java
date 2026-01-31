package com.joaquin_roldan.trainup_v2.controller;


import com.joaquin_roldan.trainup_v2.dtos.routine.CreateRoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.UpdateRoutineRequest;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/routines")
@RequiredArgsConstructor
public class RoutineController {

    private final RoutineService routineService;

    @PostMapping
    public ResponseEntity<RoutineDTO> create(@RequestBody CreateRoutineRequest routineRequest){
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
    public ResponseEntity<RoutineDTO> update(@PathVariable Long id, @RequestBody UpdateRoutineRequest routineRequest){
        RoutineDTO updatedRoutine = routineService.update(id, routineRequest);
        return ResponseEntity.ok(updatedRoutine);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        routineService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
