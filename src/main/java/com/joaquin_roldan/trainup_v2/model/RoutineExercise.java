package com.joaquin_roldan.trainup_v2.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="routine_exercises")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class RoutineExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "routine_id")
    @Setter(AccessLevel.NONE)
    private Routine routine;

    @ManyToOne
    @JoinColumn(name = "exercise_id")
    @Setter(AccessLevel.NONE)
    private Exercise exercise;

    private int reps;
    private int sets;
    private int orderInRoutine;

    @Builder
    public RoutineExercise(Routine routine, Exercise exercise, int reps, int sets, int orderInRoutine) {
        this.routine = routine;
        this.exercise = exercise;
        this.reps = reps;
        this.sets = sets;
        this.orderInRoutine = orderInRoutine;
    }
}
