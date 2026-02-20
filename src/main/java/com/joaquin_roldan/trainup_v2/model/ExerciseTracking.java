package com.joaquin_roldan.trainup_v2.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class ExerciseTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "routine_tracking_id")
    private RoutineTracking routineTracking;

    @ManyToOne
    @JoinColumn(name = "routine_exercise_id")
    private RoutineExercise routineExercise;

    private boolean completed=false;

    ExerciseTracking(RoutineTracking routineTracking, RoutineExercise routineExercise){
        this.routineTracking = routineTracking;
        this.routineExercise = routineExercise;
    }

    void complete(){
        completed = true;
    }

}
