package com.joaquin_roldan.trainup_v2.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ExerciseTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne
    private RoutineTracking routineTracking;

    @ManyToOne
    private RoutineExercise routineExercise;

    private boolean completed=false;


}
